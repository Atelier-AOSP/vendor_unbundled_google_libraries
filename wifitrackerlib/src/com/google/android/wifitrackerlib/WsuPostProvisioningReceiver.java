/*
 * SPDX-License-Identifier: Apache-2.0
 */

package com.google.android.wifitrackerlib;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.net.wifi.ScanResult;
import android.net.wifi.WifiConfiguration;
import android.net.wifi.WifiManager;
import android.net.wifi.WifiNetworkSuggestion;
import android.net.wifi.hotspot2.PasspointConfiguration;
import android.text.TextUtils;
import android.util.Log;
import android.util.Pair;

import com.android.wifitrackerlib.Utils;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.stream.Collectors;

/** Connects to the best network a WSU service just provisioned. */
public class WsuPostProvisioningReceiver extends BroadcastReceiver {
    private static final String TAG = "WsuPostProvisioningReceiver";

    private static final String ACTION_WSU_POST_PROVISIONING =
            "android.net.wifi.wsu.action.WSU_POST_PROVISIONING";
    private static final String EXTRA_PROVISIONED_PROFILES = "provisioned_profiles";
    private static final String EXTRA_USING_SUGGESTION_API = "using_suggestion_api";

    WifiManager mWifiManager = null;

    @Override
    public void onReceive(Context context, Intent intent) {
        if (!intent.getAction().equals(ACTION_WSU_POST_PROVISIONING)) {
            return;
        }
        Log.d(TAG, "process the provisioned profiles, connect to the best available network.");
        String referrer = intent.getStringExtra(Intent.EXTRA_REFERRER_NAME);
        List<WifiNetworkSuggestion> profiles =
                intent.getParcelableArrayListExtra(EXTRA_PROVISIONED_PROFILES);
        boolean usingSuggestionApi = intent.getBooleanExtra(EXTRA_USING_SUGGESTION_API, false);
        if (profiles == null || profiles.size() == 0 || TextUtils.isEmpty(referrer)) {
            Log.e(TAG, "Invalid data received, do nothing.");
            return;
        }
        mWifiManager = context.getSystemService(WifiManager.class);
        if (mWifiManager == null) {
            Log.e(TAG, "WifiManger is not available.");
            return;
        }

        PendingResult pendingResult = goAsync();
        WifiManager.ScanResultsCallback scanResultsCallback =
                new WifiManager.ScanResultsCallback() {
                    @Override
                    public void onScanResultsAvailable() {
                        connectToCandidate(
                                getConnectingCandidate(referrer, profiles, usingSuggestionApi),
                                referrer);
                        mWifiManager.unregisterScanResultsCallback(this);
                        pendingResult.finish();
                    }
                };
        ExecutorService executor = Executors.newSingleThreadExecutor();
        executor.execute(() -> {
            mWifiManager.startScan();
            mWifiManager.registerScanResultsCallback(executor, scanResultsCallback);
        });
    }

    private void connectToCandidate(Optional<CandidateWifiConfig> candidate, String referrer) {
        candidate.ifPresent(c -> {
            mWifiManager.connect(c.wifiConfigFromSystem.networkId, null);
            Log.d(
                    TAG,
                    "Trying connect to network"
                            + c.wifiConfigFromSystem.getKey()
                            + ", network id: "
                            + c.wifiConfigFromSystem.networkId);
        });
    }

    Optional<CandidateWifiConfig> getConnectingCandidate(
            String referrer, List<WifiNetworkSuggestion> profiles, boolean usingSuggestionApi) {
        List<ScanResult> scanResults = mWifiManager.getScanResults();
        List<CandidateWifiConfig> candidates = new ArrayList<>();
        candidates.addAll(getPasspointCandidates(referrer, profiles, scanResults));
        if (usingSuggestionApi) {
            candidates.addAll(getSuggestedNonPasspointCandidates(referrer, profiles, scanResults));
        } else {
            candidates.addAll(getSavedNonPasspointCandidates(referrer, profiles, scanResults));
        }
        if (candidates.size() == 0) {
            Log.d(TAG, "There is no any matched candidate network for connecting.");
            return Optional.empty();
        }
        // Home networks first, then the highest suggestion priority, then the strongest signal.
        candidates.sort((a, b) -> {
            if (!a.isRoaming && b.isRoaming) {
                return -1;
            }
            if (a.isRoaming && !b.isRoaming) {
                return 1;
            }
            if (a.priority != b.priority) {
                return b.priority - a.priority;
            }
            return b.bestScanResult.level - a.bestScanResult.level;
        });
        return Optional.of(candidates.get(0));
    }

    List<CandidateWifiConfig> getPasspointCandidates(
            String referrer, List<WifiNetworkSuggestion> profiles, List<ScanResult> scanResults) {
        List<Pair<WifiConfiguration, Map<Integer, List<ScanResult>>>> matchingConfigs =
                mWifiManager.getAllMatchingWifiConfigs(scanResults);
        List<CandidateWifiConfig> candidates = new ArrayList<>();
        for (WifiNetworkSuggestion suggestion : profiles) {
            PasspointConfiguration passpointConfig = suggestion.getPasspointConfig();
            if (passpointConfig == null) {
                continue;
            }
            String uniqueId = passpointConfig.getUniqueId();
            for (Pair<WifiConfiguration, Map<Integer, List<ScanResult>>> match : matchingConfigs) {
                WifiConfiguration config = match.first;
                if (!TextUtils.equals(config.getKey(), uniqueId)
                        || !TextUtils.equals(config.creatorName, referrer)) {
                    continue;
                }
                List<ScanResult> homeScans = match.second.get(WifiManager.PASSPOINT_HOME_NETWORK);
                List<ScanResult> roamingScans =
                        match.second.get(WifiManager.PASSPOINT_ROAMING_NETWORK);
                if (homeScans != null && !homeScans.isEmpty()) {
                    candidates.add(
                            new CandidateWifiConfig(
                                    config,
                                    Utils.getBestScanResultByLevel(homeScans),
                                    false /* isRoaming */,
                                    suggestion.getPriority()));
                }
                if (roamingScans != null && !roamingScans.isEmpty()) {
                    candidates.add(
                            new CandidateWifiConfig(
                                    config,
                                    Utils.getBestScanResultByLevel(roamingScans),
                                    true /* isRoaming */,
                                    suggestion.getPriority()));
                }
            }
        }
        return candidates;
    }

    List<CandidateWifiConfig> getSavedNonPasspointCandidates(
            String referrer, List<WifiNetworkSuggestion> profiles, List<ScanResult> scanResults) {
        List<CandidateWifiConfig> candidates = new ArrayList<>();
        Map<WifiNetworkSuggestion, List<ScanResult>> matchingScans =
                mWifiManager.getMatchingScanResults(profiles, scanResults);
        List<WifiConfiguration> savedConfigs =
                mWifiManager.getConfiguredNetworks().stream()
                        .filter(config -> TextUtils.equals(config.creatorName, referrer))
                        .collect(Collectors.toList());
        for (Map.Entry<WifiNetworkSuggestion, List<ScanResult>> entry : matchingScans.entrySet()) {
            if (entry.getKey().getPasspointConfig() != null) {
                continue;
            }
            for (WifiConfiguration config : savedConfigs) {
                Optional<CandidateWifiConfig> candidate = getHomeCandidateIfMatched(config, entry);
                if (candidate.isPresent()) {
                    candidates.add(candidate.get());
                    Log.d(TAG, "matched a saved network: " + config.getKey());
                    break;
                }
            }
        }
        return candidates;
    }

    List<CandidateWifiConfig> getSuggestedNonPasspointCandidates(
            String referrer, List<WifiNetworkSuggestion> profiles, List<ScanResult> scanResults) {
        List<CandidateWifiConfig> candidates = new ArrayList<>();
        Map<WifiNetworkSuggestion, List<ScanResult>> matchingScans =
                mWifiManager.getMatchingScanResults(profiles, scanResults);
        List<WifiConfiguration> suggestedConfigs =
                mWifiManager
                        .getWifiConfigForMatchedNetworkSuggestionsSharedWithUser(scanResults)
                        .stream()
                        .filter(config -> TextUtils.equals(config.creatorName, referrer))
                        .collect(Collectors.toList());
        Log.d(TAG, "matched suggestions size " + suggestedConfigs.size());
        for (Map.Entry<WifiNetworkSuggestion, List<ScanResult>> entry : matchingScans.entrySet()) {
            if (entry.getKey().getPasspointConfig() != null) {
                continue;
            }
            for (WifiConfiguration config : suggestedConfigs) {
                Optional<CandidateWifiConfig> candidate = getHomeCandidateIfMatched(config, entry);
                if (candidate.isPresent()) {
                    candidates.add(candidate.get());
                    break;
                }
            }
        }
        return candidates;
    }

    private Optional<CandidateWifiConfig> getHomeCandidateIfMatched(
            WifiConfiguration config, Map.Entry<WifiNetworkSuggestion, List<ScanResult>> entry) {
        WifiConfiguration suggestedConfig = entry.getKey().getWifiConfiguration();
        if (config.carrierId != suggestedConfig.carrierId
                && !TextUtils.equals(config.getKey(), suggestedConfig.getKey())) {
            return Optional.empty();
        }
        return Optional.of(
                new CandidateWifiConfig(
                        config,
                        Utils.getBestScanResultByLevel(entry.getValue()),
                        false /* isRoaming */,
                        entry.getKey().getPriority()));
    }

    static final class CandidateWifiConfig {
        public WifiConfiguration wifiConfigFromSystem;
        public ScanResult bestScanResult;
        public boolean isRoaming;
        public int priority;

        CandidateWifiConfig(
                WifiConfiguration wifiConfigFromSystem,
                ScanResult bestScanResult,
                boolean isRoaming,
                int priority) {
            this.wifiConfigFromSystem = wifiConfigFromSystem;
            this.bestScanResult = bestScanResult;
            this.isRoaming = isRoaming;
            this.priority = priority;
        }
    }
}
