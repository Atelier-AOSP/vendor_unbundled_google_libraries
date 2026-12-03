/*
 * SPDX-License-Identifier: Apache-2.0
 */

package com.google.android.apps.miphone.aiai.matchmaker.overview.api.generatedv2;

import android.os.Bundle;

import com.google.android.apps.miphone.aiai.matchmaker.overview.api.generatedv2.SuggestParcelables.ContentRect;
import com.google.android.apps.miphone.aiai.matchmaker.overview.api.generatedv2.SuggestParcelables.DebugInfo;
import com.google.android.apps.miphone.aiai.matchmaker.overview.api.generatedv2.SuggestParcelables.InteractionType;
import com.google.android.apps.miphone.aiai.matchmaker.overview.api.generatedv2.SuggestParcelables.SetupInfo;
import com.google.android.apps.miphone.aiai.matchmaker.overview.api.generatedv2.SuggestParcelables.Stats;

import java.util.ArrayList;
import java.util.List;

/** Bundle-serialized screen content types shared with Android System Intelligence. */
public final class ContentParcelables {
    private ContentParcelables() {}

    public static final class Contents {
        public String id;
        public long screenSessionId;
        public List<ContentGroup> contentGroups;
        public Stats stats;
        public DebugInfo debugInfo;
        public String opaquePayload;
        public SetupInfo setupInfo;
        public String contentUri;

        public static Contents create(Bundle bundle) {
            Contents contents = new Contents();
            if (bundle.containsKey("id")) {
                contents.id = bundle.getString("id");
            }
            if (bundle.containsKey("screenSessionId")) {
                contents.screenSessionId = bundle.getLong("screenSessionId");
            }
            if (bundle.containsKey("contentGroups")) {
                ArrayList<Bundle> groupBundles = bundle.getParcelableArrayList("contentGroups");
                if (groupBundles == null) {
                    contents.contentGroups = null;
                } else {
                    contents.contentGroups = new ArrayList<>(groupBundles.size());
                    for (Bundle groupBundle : groupBundles) {
                        contents.contentGroups.add(
                                groupBundle == null ? null : ContentGroup.create(groupBundle));
                    }
                }
            }
            if (bundle.containsKey("stats")) {
                Bundle statsBundle = bundle.getBundle("stats");
                contents.stats = statsBundle == null ? null : Stats.create(statsBundle);
            }
            if (bundle.containsKey("debugInfo")) {
                Bundle debugInfoBundle = bundle.getBundle("debugInfo");
                contents.debugInfo =
                        debugInfoBundle == null ? null : DebugInfo.create(debugInfoBundle);
            }
            if (bundle.containsKey("opaquePayload")) {
                contents.opaquePayload = bundle.getString("opaquePayload");
            }
            if (bundle.containsKey("setupInfo")) {
                Bundle setupInfoBundle = bundle.getBundle("setupInfo");
                contents.setupInfo =
                        setupInfoBundle == null ? null : SetupInfo.create(setupInfoBundle);
            }
            if (bundle.containsKey("contentUri")) {
                contents.contentUri = bundle.getString("contentUri");
            }
            return contents;
        }

        public Bundle writeToBundle() {
            Bundle bundle = new Bundle();
            bundle.putString("id", id);
            bundle.putLong("screenSessionId", screenSessionId);
            if (contentGroups == null) {
                bundle.putParcelableArrayList("contentGroups", null);
            } else {
                ArrayList<Bundle> groupBundles = new ArrayList<>(contentGroups.size());
                for (ContentGroup contentGroup : contentGroups) {
                    groupBundles.add(contentGroup == null ? null : contentGroup.writeToBundle());
                }
                bundle.putParcelableArrayList("contentGroups", groupBundles);
            }
            bundle.putBundle("stats", stats == null ? null : stats.writeToBundle());
            bundle.putBundle("debugInfo", debugInfo == null ? null : debugInfo.writeToBundle());
            bundle.putString("opaquePayload", opaquePayload);
            bundle.putBundle("setupInfo", setupInfo == null ? null : setupInfo.writeToBundle());
            bundle.putString("contentUri", contentUri);
            return bundle;
        }
    }

    public static final class ContentGroup {
        public List<ContentRect> contentRects;
        public List<Selection> selections;
        public String text;
        public int numLines;
        public List<SearchSuggestion> searchSuggestions;

        public static ContentGroup create(Bundle bundle) {
            ContentGroup contentGroup = new ContentGroup();
            if (bundle.containsKey("contentRects")) {
                ArrayList<Bundle> rectBundles = bundle.getParcelableArrayList("contentRects");
                if (rectBundles == null) {
                    contentGroup.contentRects = null;
                } else {
                    contentGroup.contentRects = new ArrayList<>(rectBundles.size());
                    for (Bundle rectBundle : rectBundles) {
                        contentGroup.contentRects.add(
                                rectBundle == null ? null : ContentRect.create(rectBundle));
                    }
                }
            }
            if (bundle.containsKey("selections")) {
                ArrayList<Bundle> selectionBundles = bundle.getParcelableArrayList("selections");
                if (selectionBundles == null) {
                    contentGroup.selections = null;
                } else {
                    contentGroup.selections = new ArrayList<>(selectionBundles.size());
                    for (Bundle selectionBundle : selectionBundles) {
                        contentGroup.selections.add(
                                selectionBundle == null ? null : Selection.create(selectionBundle));
                    }
                }
            }
            if (bundle.containsKey("text")) {
                contentGroup.text = bundle.getString("text");
            }
            if (bundle.containsKey("numLines")) {
                contentGroup.numLines = bundle.getInt("numLines");
            }
            if (bundle.containsKey("searchSuggestions")) {
                ArrayList<Bundle> suggestionBundles =
                        bundle.getParcelableArrayList("searchSuggestions");
                if (suggestionBundles == null) {
                    contentGroup.searchSuggestions = null;
                } else {
                    contentGroup.searchSuggestions = new ArrayList<>(suggestionBundles.size());
                    for (Bundle suggestionBundle : suggestionBundles) {
                        contentGroup.searchSuggestions.add(
                                suggestionBundle == null
                                        ? null
                                        : SearchSuggestion.create(suggestionBundle));
                    }
                }
            }
            return contentGroup;
        }

        public Bundle writeToBundle() {
            Bundle bundle = new Bundle();
            if (contentRects == null) {
                bundle.putParcelableArrayList("contentRects", null);
            } else {
                ArrayList<Bundle> rectBundles = new ArrayList<>(contentRects.size());
                for (ContentRect contentRect : contentRects) {
                    rectBundles.add(contentRect == null ? null : contentRect.writeToBundle());
                }
                bundle.putParcelableArrayList("contentRects", rectBundles);
            }
            if (selections == null) {
                bundle.putParcelableArrayList("selections", null);
            } else {
                ArrayList<Bundle> selectionBundles = new ArrayList<>(selections.size());
                for (Selection selection : selections) {
                    selectionBundles.add(selection == null ? null : selection.writeToBundle());
                }
                bundle.putParcelableArrayList("selections", selectionBundles);
            }
            bundle.putString("text", text);
            bundle.putInt("numLines", numLines);
            if (searchSuggestions == null) {
                bundle.putParcelableArrayList("searchSuggestions", null);
            } else {
                ArrayList<Bundle> suggestionBundles = new ArrayList<>(searchSuggestions.size());
                for (SearchSuggestion searchSuggestion : searchSuggestions) {
                    suggestionBundles.add(
                            searchSuggestion == null ? null : searchSuggestion.writeToBundle());
                }
                bundle.putParcelableArrayList("searchSuggestions", suggestionBundles);
            }
            return bundle;
        }
    }

    public static final class Selection {
        public List<Integer> rectIndices;
        public String id;
        public boolean isSmartSelection;
        public int suggestedPresentationMode;
        public String opaquePayload;
        public InteractionType interactionType;
        public int contentGroupIndex;

        public static Selection create(Bundle bundle) {
            Selection selection = new Selection();
            if (bundle.containsKey("rectIndices")) {
                selection.rectIndices = bundle.getIntegerArrayList("rectIndices");
            }
            if (bundle.containsKey("id")) {
                selection.id = bundle.getString("id");
            }
            if (bundle.containsKey("isSmartSelection")) {
                selection.isSmartSelection = bundle.getBoolean("isSmartSelection");
            }
            if (bundle.containsKey("suggestedPresentationMode")) {
                selection.suggestedPresentationMode = bundle.getInt("suggestedPresentationMode");
            }
            if (bundle.containsKey("opaquePayload")) {
                selection.opaquePayload = bundle.getString("opaquePayload");
            }
            if (bundle.containsKey("interactionType")) {
                Bundle interactionTypeBundle = bundle.getBundle("interactionType");
                selection.interactionType =
                        interactionTypeBundle == null
                                ? null
                                : InteractionType.create(interactionTypeBundle);
            }
            if (bundle.containsKey("contentGroupIndex")) {
                selection.contentGroupIndex = bundle.getInt("contentGroupIndex");
            }
            return selection;
        }

        public Bundle writeToBundle() {
            Bundle bundle = new Bundle();
            bundle.putIntegerArrayList(
                    "rectIndices", rectIndices == null ? null : new ArrayList<>(rectIndices));
            bundle.putString("id", id);
            bundle.putBoolean("isSmartSelection", isSmartSelection);
            bundle.putInt("suggestedPresentationMode", suggestedPresentationMode);
            bundle.putString("opaquePayload", opaquePayload);
            bundle.putBundle(
                    "interactionType",
                    interactionType == null ? null : interactionType.writeToBundle());
            bundle.putInt("contentGroupIndex", contentGroupIndex);
            return bundle;
        }
    }

    public static final class SearchSuggestion {
        public AppActionSuggestion appActionSuggestion;
        public AppIcon appIcon;
        public ExecutionInfo executionInfo;
        public float confScore;

        public static SearchSuggestion create(Bundle bundle) {
            SearchSuggestion searchSuggestion = new SearchSuggestion();
            if (bundle.containsKey("appActionSuggestion")) {
                Bundle suggestionBundle = bundle.getBundle("appActionSuggestion");
                searchSuggestion.appActionSuggestion =
                        suggestionBundle == null
                                ? null
                                : AppActionSuggestion.create(suggestionBundle);
            }
            if (bundle.containsKey("appIcon")) {
                Bundle appIconBundle = bundle.getBundle("appIcon");
                searchSuggestion.appIcon =
                        appIconBundle == null ? null : AppIcon.create(appIconBundle);
            }
            if (bundle.containsKey("executionInfo")) {
                Bundle executionInfoBundle = bundle.getBundle("executionInfo");
                searchSuggestion.executionInfo =
                        executionInfoBundle == null
                                ? null
                                : ExecutionInfo.create(executionInfoBundle);
            }
            if (bundle.containsKey("confScore")) {
                searchSuggestion.confScore = bundle.getFloat("confScore");
            }
            return searchSuggestion;
        }

        public Bundle writeToBundle() {
            Bundle bundle = new Bundle();
            bundle.putBundle(
                    "appActionSuggestion",
                    appActionSuggestion == null ? null : appActionSuggestion.writeToBundle());
            bundle.putBundle("appIcon", appIcon == null ? null : appIcon.writeToBundle());
            bundle.putBundle(
                    "executionInfo", executionInfo == null ? null : executionInfo.writeToBundle());
            bundle.putFloat("confScore", confScore);
            return bundle;
        }
    }

    public static final class AppActionSuggestion {
        public String displayText;
        public String subtitle;

        public static AppActionSuggestion create(Bundle bundle) {
            AppActionSuggestion appActionSuggestion = new AppActionSuggestion();
            if (bundle.containsKey("displayText")) {
                appActionSuggestion.displayText = bundle.getString("displayText");
            }
            if (bundle.containsKey("subtitle")) {
                appActionSuggestion.subtitle = bundle.getString("subtitle");
            }
            return appActionSuggestion;
        }

        public Bundle writeToBundle() {
            Bundle bundle = new Bundle();
            bundle.putString("displayText", displayText);
            bundle.putString("subtitle", subtitle);
            return bundle;
        }
    }

    public static final class AppIcon {
        public String iconUri;
        public AppPackage appPackage;
        public AppIconType appIconType;

        public static AppIcon create(Bundle bundle) {
            AppIcon appIcon = new AppIcon();
            if (bundle.containsKey("iconUri")) {
                appIcon.iconUri = bundle.getString("iconUri");
            }
            if (bundle.containsKey("appPackage")) {
                Bundle appPackageBundle = bundle.getBundle("appPackage");
                appIcon.appPackage =
                        appPackageBundle == null ? null : AppPackage.create(appPackageBundle);
            }
            if (bundle.containsKey("appIconType")) {
                Bundle appIconTypeBundle = bundle.getBundle("appIconType");
                appIcon.appIconType =
                        appIconTypeBundle == null ? null : AppIconType.create(appIconTypeBundle);
            }
            return appIcon;
        }

        public Bundle writeToBundle() {
            Bundle bundle = new Bundle();
            bundle.putString("iconUri", iconUri);
            bundle.putBundle("appPackage", appPackage == null ? null : appPackage.writeToBundle());
            bundle.putBundle(
                    "appIconType", appIconType == null ? null : appIconType.writeToBundle());
            return bundle;
        }
    }

    public static final class AppPackage {
        public String packageName;

        public static AppPackage create(Bundle bundle) {
            AppPackage appPackage = new AppPackage();
            if (bundle.containsKey("packageName")) {
                appPackage.packageName = bundle.getString("packageName");
            }
            return appPackage;
        }

        public Bundle writeToBundle() {
            Bundle bundle = new Bundle();
            bundle.putString("packageName", packageName);
            return bundle;
        }
    }

    /**
     * Stock R8 merged this class into {@link AppPackage}, which has the same shape. The class name
     * follows the {@code executionInfo} key like every other type here (???); the field is the
     * {@code deeplinkUri} key.
     */
    public static final class ExecutionInfo {
        public String deeplinkUri;

        public static ExecutionInfo create(Bundle bundle) {
            ExecutionInfo executionInfo = new ExecutionInfo();
            if (bundle.containsKey("deeplinkUri")) {
                executionInfo.deeplinkUri = bundle.getString("deeplinkUri");
            }
            return executionInfo;
        }

        public Bundle writeToBundle() {
            Bundle bundle = new Bundle();
            bundle.putString("deeplinkUri", deeplinkUri);
            return bundle;
        }
    }

    public enum AppIconType {
        UNDEFINED(0),
        URI(1),
        DRAWABLE(2);

        public final int value;

        AppIconType(int value) {
            this.value = value;
        }

        public static AppIconType create(Bundle bundle) {
            switch (bundle.getInt("value")) {
                case 0:
                    return UNDEFINED;
                case 1:
                    return URI;
                case 2:
                    return DRAWABLE;
                default:
                    return null;
            }
        }

        public Bundle writeToBundle() {
            Bundle bundle = new Bundle();
            bundle.putInt("value", value);
            return bundle;
        }
    }
}
