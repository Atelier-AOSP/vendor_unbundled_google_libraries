/*
 * SPDX-License-Identifier: Apache-2.0
 */

package com.google.android.apps.miphone.aiai.matchmaker.overview.api.generatedv2;

import android.os.Bundle;

import java.util.ArrayList;
import java.util.List;

/**
 * Bundle-serialized suggestion types shared with Android System Intelligence.
 *
 * <p>Stock keeps only what SystemUI uses: R8 inlined most create/writeToBundle methods into their
 * callers and removed unused fields. Fields carry their Bundle key as name.
 */
public final class SuggestParcelables {
    private SuggestParcelables() {}

    public static final class Entities {
        public String id;
        public boolean success;
        public List<Entity> entities;
        public Stats stats;
        public DebugInfo debugInfo;
        public ExtrasInfo extrasInfo;
        public String opaquePayload;
        public SetupInfo setupInfo;

        public static Entities create(Bundle bundle) {
            Entities entities = new Entities();
            if (bundle.containsKey("id")) {
                entities.id = bundle.getString("id");
            }
            if (bundle.containsKey("success")) {
                entities.success = bundle.getBoolean("success");
            }
            if (bundle.containsKey("entities")) {
                ArrayList<Bundle> entityBundles = bundle.getParcelableArrayList("entities");
                if (entityBundles == null) {
                    entities.entities = null;
                } else {
                    entities.entities = new ArrayList<>(entityBundles.size());
                    for (Bundle entityBundle : entityBundles) {
                        entities.entities.add(
                                entityBundle == null ? null : Entity.create(entityBundle));
                    }
                }
            }
            if (bundle.containsKey("stats")) {
                Bundle statsBundle = bundle.getBundle("stats");
                entities.stats = statsBundle == null ? null : Stats.create(statsBundle);
            }
            if (bundle.containsKey("debugInfo")) {
                Bundle debugInfoBundle = bundle.getBundle("debugInfo");
                entities.debugInfo =
                        debugInfoBundle == null ? null : DebugInfo.create(debugInfoBundle);
            }
            if (bundle.containsKey("extrasInfo")) {
                Bundle extrasInfoBundle = bundle.getBundle("extrasInfo");
                entities.extrasInfo =
                        extrasInfoBundle == null ? null : ExtrasInfo.create(extrasInfoBundle);
            }
            if (bundle.containsKey("opaquePayload")) {
                entities.opaquePayload = bundle.getString("opaquePayload");
            }
            if (bundle.containsKey("setupInfo")) {
                Bundle setupInfoBundle = bundle.getBundle("setupInfo");
                entities.setupInfo =
                        setupInfoBundle == null ? null : SetupInfo.create(setupInfoBundle);
            }
            return entities;
        }

        public Bundle writeToBundle() {
            Bundle bundle = new Bundle();
            bundle.putString("id", id);
            bundle.putBoolean("success", success);
            if (entities == null) {
                bundle.putParcelableArrayList("entities", null);
            } else {
                ArrayList<Bundle> entityBundles = new ArrayList<>(entities.size());
                for (Entity entity : entities) {
                    entityBundles.add(entity == null ? null : entity.writeToBundle());
                }
                bundle.putParcelableArrayList("entities", entityBundles);
            }
            bundle.putBundle("stats", stats == null ? null : stats.writeToBundle());
            bundle.putBundle("debugInfo", debugInfo == null ? null : debugInfo.writeToBundle());
            bundle.putBundle("extrasInfo", extrasInfo == null ? null : extrasInfo.writeToBundle());
            bundle.putString("opaquePayload", opaquePayload);
            bundle.putBundle("setupInfo", setupInfo == null ? null : setupInfo.writeToBundle());
            return bundle;
        }
    }

    public static final class Entity {
        public String id;
        public List<ActionGroup> actions;
        public List<EntitySpan> entitySpans;
        public String searchQueryHint;
        public String annotationTypeName;
        public String annotationSourceName;
        public String verticalTypeName;
        public float annotationScore;
        public int contentGroupIndex;
        public int selectionIndex;
        public boolean isSmartSelection;
        public int suggestedPresentationMode;
        public int numWords;
        public int startIndex;
        public int endIndex;
        public String opaquePayload;
        public InteractionType interactionType;
        public boolean shouldStartForResult;
        public List<String> kgCollections;

        public static Entity create(Bundle bundle) {
            Entity entity = new Entity();
            if (bundle.containsKey("id")) {
                entity.id = bundle.getString("id");
            }
            if (bundle.containsKey("actions")) {
                ArrayList<Bundle> actionBundles = bundle.getParcelableArrayList("actions");
                if (actionBundles == null) {
                    entity.actions = null;
                } else {
                    entity.actions = new ArrayList<>(actionBundles.size());
                    for (Bundle actionBundle : actionBundles) {
                        entity.actions.add(
                                actionBundle == null ? null : ActionGroup.create(actionBundle));
                    }
                }
            }
            if (bundle.containsKey("entitySpans")) {
                ArrayList<Bundle> spanBundles = bundle.getParcelableArrayList("entitySpans");
                if (spanBundles == null) {
                    entity.entitySpans = null;
                } else {
                    entity.entitySpans = new ArrayList<>(spanBundles.size());
                    for (Bundle spanBundle : spanBundles) {
                        entity.entitySpans.add(
                                spanBundle == null ? null : EntitySpan.create(spanBundle));
                    }
                }
            }
            if (bundle.containsKey("searchQueryHint")) {
                entity.searchQueryHint = bundle.getString("searchQueryHint");
            }
            if (bundle.containsKey("annotationTypeName")) {
                entity.annotationTypeName = bundle.getString("annotationTypeName");
            }
            if (bundle.containsKey("annotationSourceName")) {
                entity.annotationSourceName = bundle.getString("annotationSourceName");
            }
            if (bundle.containsKey("verticalTypeName")) {
                entity.verticalTypeName = bundle.getString("verticalTypeName");
            }
            if (bundle.containsKey("annotationScore")) {
                entity.annotationScore = bundle.getFloat("annotationScore");
            }
            if (bundle.containsKey("contentGroupIndex")) {
                entity.contentGroupIndex = bundle.getInt("contentGroupIndex");
            }
            if (bundle.containsKey("selectionIndex")) {
                entity.selectionIndex = bundle.getInt("selectionIndex");
            }
            if (bundle.containsKey("isSmartSelection")) {
                entity.isSmartSelection = bundle.getBoolean("isSmartSelection");
            }
            if (bundle.containsKey("suggestedPresentationMode")) {
                entity.suggestedPresentationMode = bundle.getInt("suggestedPresentationMode");
            }
            if (bundle.containsKey("numWords")) {
                entity.numWords = bundle.getInt("numWords");
            }
            if (bundle.containsKey("startIndex")) {
                entity.startIndex = bundle.getInt("startIndex");
            }
            if (bundle.containsKey("endIndex")) {
                entity.endIndex = bundle.getInt("endIndex");
            }
            if (bundle.containsKey("opaquePayload")) {
                entity.opaquePayload = bundle.getString("opaquePayload");
            }
            if (bundle.containsKey("interactionType")) {
                Bundle interactionTypeBundle = bundle.getBundle("interactionType");
                entity.interactionType =
                        interactionTypeBundle == null
                                ? null
                                : InteractionType.create(interactionTypeBundle);
            }
            if (bundle.containsKey("shouldStartForResult")) {
                entity.shouldStartForResult = bundle.getBoolean("shouldStartForResult");
            }
            if (bundle.containsKey("kgCollections")) {
                entity.kgCollections = bundle.getStringArrayList("kgCollections");
            }
            return entity;
        }

        public Bundle writeToBundle() {
            Bundle bundle = new Bundle();
            bundle.putString("id", id);
            if (actions == null) {
                bundle.putParcelableArrayList("actions", null);
            } else {
                ArrayList<Bundle> actionBundles = new ArrayList<>(actions.size());
                for (ActionGroup actionGroup : actions) {
                    actionBundles.add(actionGroup == null ? null : actionGroup.writeToBundle());
                }
                bundle.putParcelableArrayList("actions", actionBundles);
            }
            if (entitySpans == null) {
                bundle.putParcelableArrayList("entitySpans", null);
            } else {
                ArrayList<Bundle> spanBundles = new ArrayList<>(entitySpans.size());
                for (EntitySpan entitySpan : entitySpans) {
                    spanBundles.add(entitySpan == null ? null : entitySpan.writeToBundle());
                }
                bundle.putParcelableArrayList("entitySpans", spanBundles);
            }
            bundle.putString("searchQueryHint", searchQueryHint);
            bundle.putString("annotationTypeName", annotationTypeName);
            bundle.putString("annotationSourceName", annotationSourceName);
            bundle.putString("verticalTypeName", verticalTypeName);
            bundle.putFloat("annotationScore", annotationScore);
            bundle.putInt("contentGroupIndex", contentGroupIndex);
            bundle.putInt("selectionIndex", selectionIndex);
            bundle.putBoolean("isSmartSelection", isSmartSelection);
            bundle.putInt("suggestedPresentationMode", suggestedPresentationMode);
            bundle.putInt("numWords", numWords);
            bundle.putInt("startIndex", startIndex);
            bundle.putInt("endIndex", endIndex);
            bundle.putString("opaquePayload", opaquePayload);
            bundle.putBundle(
                    "interactionType",
                    interactionType == null ? null : interactionType.writeToBundle());
            bundle.putBoolean("shouldStartForResult", shouldStartForResult);
            bundle.putStringArrayList(
                    "kgCollections", kgCollections == null ? null : new ArrayList<>(kgCollections));
            return bundle;
        }
    }

    public static final class ActionGroup {
        public String id;
        public String displayName;
        public Action mainAction;
        public List<Action> alternateActions;
        public boolean isHiddenAction;
        public String opaquePayload;

        public static ActionGroup create(Bundle bundle) {
            ActionGroup actionGroup = new ActionGroup();
            if (bundle.containsKey("id")) {
                actionGroup.id = bundle.getString("id");
            }
            if (bundle.containsKey("displayName")) {
                actionGroup.displayName = bundle.getString("displayName");
            }
            if (bundle.containsKey("mainAction")) {
                Bundle mainActionBundle = bundle.getBundle("mainAction");
                actionGroup.mainAction =
                        mainActionBundle == null ? null : Action.create(mainActionBundle);
            }
            if (bundle.containsKey("alternateActions")) {
                ArrayList<Bundle> actionBundles = bundle.getParcelableArrayList("alternateActions");
                if (actionBundles == null) {
                    actionGroup.alternateActions = null;
                } else {
                    actionGroup.alternateActions = new ArrayList<>(actionBundles.size());
                    for (Bundle actionBundle : actionBundles) {
                        actionGroup.alternateActions.add(
                                actionBundle == null ? null : Action.create(actionBundle));
                    }
                }
            }
            if (bundle.containsKey("isHiddenAction")) {
                actionGroup.isHiddenAction = bundle.getBoolean("isHiddenAction");
            }
            if (bundle.containsKey("opaquePayload")) {
                actionGroup.opaquePayload = bundle.getString("opaquePayload");
            }
            return actionGroup;
        }

        public Bundle writeToBundle() {
            Bundle bundle = new Bundle();
            bundle.putString("id", id);
            bundle.putString("displayName", displayName);
            bundle.putBundle("mainAction", mainAction == null ? null : mainAction.writeToBundle());
            if (alternateActions == null) {
                bundle.putParcelableArrayList("alternateActions", null);
            } else {
                ArrayList<Bundle> actionBundles = new ArrayList<>(alternateActions.size());
                for (Action action : alternateActions) {
                    actionBundles.add(action == null ? null : action.writeToBundle());
                }
                bundle.putParcelableArrayList("alternateActions", actionBundles);
            }
            bundle.putBoolean("isHiddenAction", isHiddenAction);
            bundle.putString("opaquePayload", opaquePayload);
            return bundle;
        }
    }

    public static final class Action {
        public String id;
        public String displayName;
        public String dEPRECATEDIconBitmapId;
        public String fullDisplayName;
        public IntentInfo dEPRECATEDIntentInfo;
        public IntentInfo proxiedIntentInfo;
        public boolean hasProxiedIntentInfo;
        public String opaquePayload;

        public static Action create(Bundle bundle) {
            Action action = new Action();
            if (bundle.containsKey("id")) {
                action.id = bundle.getString("id");
            }
            if (bundle.containsKey("displayName")) {
                action.displayName = bundle.getString("displayName");
            }
            if (bundle.containsKey("dEPRECATEDIconBitmapId")) {
                action.dEPRECATEDIconBitmapId = bundle.getString("dEPRECATEDIconBitmapId");
            }
            if (bundle.containsKey("fullDisplayName")) {
                action.fullDisplayName = bundle.getString("fullDisplayName");
            }
            if (bundle.containsKey("dEPRECATEDIntentInfo")) {
                Bundle intentInfoBundle = bundle.getBundle("dEPRECATEDIntentInfo");
                action.dEPRECATEDIntentInfo =
                        intentInfoBundle == null ? null : IntentInfo.create(intentInfoBundle);
            }
            if (bundle.containsKey("proxiedIntentInfo")) {
                action.hasProxiedIntentInfo = true;
                Bundle intentInfoBundle = bundle.getBundle("proxiedIntentInfo");
                action.proxiedIntentInfo =
                        intentInfoBundle == null ? null : IntentInfo.create(intentInfoBundle);
            } else {
                action.hasProxiedIntentInfo = false;
            }
            if (bundle.containsKey("opaquePayload")) {
                action.opaquePayload = bundle.getString("opaquePayload");
            }
            return action;
        }

        public Bundle writeToBundle() {
            Bundle bundle = new Bundle();
            bundle.putString("id", id);
            bundle.putString("displayName", displayName);
            bundle.putString("dEPRECATEDIconBitmapId", dEPRECATEDIconBitmapId);
            bundle.putString("fullDisplayName", fullDisplayName);
            bundle.putBundle(
                    "dEPRECATEDIntentInfo",
                    dEPRECATEDIntentInfo == null ? null : dEPRECATEDIntentInfo.writeToBundle());
            bundle.putBundle(
                    "proxiedIntentInfo",
                    proxiedIntentInfo == null ? null : proxiedIntentInfo.writeToBundle());
            bundle.putString("opaquePayload", opaquePayload);
            return bundle;
        }
    }

    public static final class IntentInfo {
        public List<IntentParam> intentParams;
        public String packageName;
        public String className;
        public String action;
        public String uri;
        public String mimeType;
        public int flags;
        public IntentType intentType;

        public static IntentInfo create(Bundle bundle) {
            IntentInfo intentInfo = new IntentInfo();
            if (bundle.containsKey("intentParams")) {
                ArrayList<Bundle> paramBundles = bundle.getParcelableArrayList("intentParams");
                if (paramBundles == null) {
                    intentInfo.intentParams = null;
                } else {
                    intentInfo.intentParams = new ArrayList<>(paramBundles.size());
                    for (Bundle paramBundle : paramBundles) {
                        intentInfo.intentParams.add(
                                paramBundle == null ? null : IntentParam.create(paramBundle));
                    }
                }
            }
            if (bundle.containsKey("packageName")) {
                intentInfo.packageName = bundle.getString("packageName");
            }
            if (bundle.containsKey("className")) {
                intentInfo.className = bundle.getString("className");
            }
            if (bundle.containsKey("action")) {
                intentInfo.action = bundle.getString("action");
            }
            if (bundle.containsKey("uri")) {
                intentInfo.uri = bundle.getString("uri");
            }
            if (bundle.containsKey("mimeType")) {
                intentInfo.mimeType = bundle.getString("mimeType");
            }
            if (bundle.containsKey("flags")) {
                intentInfo.flags = bundle.getInt("flags");
            }
            if (bundle.containsKey("intentType")) {
                Bundle intentTypeBundle = bundle.getBundle("intentType");
                intentInfo.intentType =
                        intentTypeBundle == null ? null : IntentType.create(intentTypeBundle);
            }
            return intentInfo;
        }

        public Bundle writeToBundle() {
            Bundle bundle = new Bundle();
            if (intentParams == null) {
                bundle.putParcelableArrayList("intentParams", null);
            } else {
                ArrayList<Bundle> paramBundles = new ArrayList<>(intentParams.size());
                for (IntentParam intentParam : intentParams) {
                    paramBundles.add(intentParam == null ? null : intentParam.writeToBundle());
                }
                bundle.putParcelableArrayList("intentParams", paramBundles);
            }
            bundle.putString("packageName", packageName);
            bundle.putString("className", className);
            bundle.putString("action", action);
            bundle.putString("uri", uri);
            bundle.putString("mimeType", mimeType);
            bundle.putInt("flags", flags);
            bundle.putBundle("intentType", intentType == null ? null : intentType.writeToBundle());
            return bundle;
        }
    }

    public static final class IntentParam {
        public String name;
        public IntentParamType type;
        public String strValue;
        public int intValue;
        public float floatValue;
        public long longValue;
        public boolean boolValue;
        public IntentInfo intentValue;
        public String contentUri;

        public static IntentParam create(Bundle bundle) {
            IntentParam intentParam = new IntentParam();
            if (bundle.containsKey("name")) {
                intentParam.name = bundle.getString("name");
            }
            if (bundle.containsKey("type")) {
                Bundle typeBundle = bundle.getBundle("type");
                intentParam.type = typeBundle == null ? null : IntentParamType.create(typeBundle);
            }
            if (bundle.containsKey("strValue")) {
                intentParam.strValue = bundle.getString("strValue");
            }
            if (bundle.containsKey("intValue")) {
                intentParam.intValue = bundle.getInt("intValue");
            }
            if (bundle.containsKey("floatValue")) {
                intentParam.floatValue = bundle.getFloat("floatValue");
            }
            if (bundle.containsKey("longValue")) {
                intentParam.longValue = bundle.getLong("longValue");
            }
            if (bundle.containsKey("boolValue")) {
                intentParam.boolValue = bundle.getBoolean("boolValue");
            }
            if (bundle.containsKey("intentValue")) {
                Bundle intentValueBundle = bundle.getBundle("intentValue");
                intentParam.intentValue =
                        intentValueBundle == null ? null : IntentInfo.create(intentValueBundle);
            }
            if (bundle.containsKey("contentUri")) {
                intentParam.contentUri = bundle.getString("contentUri");
            }
            return intentParam;
        }

        public Bundle writeToBundle() {
            Bundle bundle = new Bundle();
            bundle.putString("name", name);
            bundle.putBundle("type", type == null ? null : type.writeToBundle());
            bundle.putString("strValue", strValue);
            bundle.putInt("intValue", intValue);
            bundle.putFloat("floatValue", floatValue);
            bundle.putLong("longValue", longValue);
            bundle.putBoolean("boolValue", boolValue);
            bundle.putBundle(
                    "intentValue", intentValue == null ? null : intentValue.writeToBundle());
            bundle.putString("contentUri", contentUri);
            return bundle;
        }
    }

    public static final class EntitySpan {
        public List<ContentRect> rects;
        public String selectionId;
        public List<Integer> rectIndices;

        public static EntitySpan create(Bundle bundle) {
            EntitySpan entitySpan = new EntitySpan();
            if (bundle.containsKey("rects")) {
                ArrayList<Bundle> rectBundles = bundle.getParcelableArrayList("rects");
                if (rectBundles == null) {
                    entitySpan.rects = null;
                } else {
                    entitySpan.rects = new ArrayList<>(rectBundles.size());
                    for (Bundle rectBundle : rectBundles) {
                        entitySpan.rects.add(
                                rectBundle == null ? null : ContentRect.create(rectBundle));
                    }
                }
            }
            if (bundle.containsKey("selectionId")) {
                entitySpan.selectionId = bundle.getString("selectionId");
            }
            if (bundle.containsKey("rectIndices")) {
                entitySpan.rectIndices = bundle.getIntegerArrayList("rectIndices");
            }
            return entitySpan;
        }

        public Bundle writeToBundle() {
            Bundle bundle = new Bundle();
            if (rects == null) {
                bundle.putParcelableArrayList("rects", null);
            } else {
                ArrayList<Bundle> rectBundles = new ArrayList<>(rects.size());
                for (ContentRect rect : rects) {
                    rectBundles.add(rect == null ? null : rect.writeToBundle());
                }
                bundle.putParcelableArrayList("rects", rectBundles);
            }
            bundle.putString("selectionId", selectionId);
            bundle.putIntegerArrayList(
                    "rectIndices", rectIndices == null ? null : new ArrayList<>(rectIndices));
            return bundle;
        }
    }

    public static final class ContentRect {
        public OnScreenRect rect;
        public String text;
        public ContentType contentType;
        public int lineId;
        public String contentUri;
        public int contentGroupIndex;
        public int beginChar;
        public int endChar;

        public static ContentRect create(Bundle bundle) {
            ContentRect contentRect = new ContentRect();
            if (bundle.containsKey("rect")) {
                Bundle rectBundle = bundle.getBundle("rect");
                contentRect.rect = rectBundle == null ? null : OnScreenRect.create(rectBundle);
            }
            if (bundle.containsKey("text")) {
                contentRect.text = bundle.getString("text");
            }
            if (bundle.containsKey("contentType")) {
                Bundle contentTypeBundle = bundle.getBundle("contentType");
                contentRect.contentType =
                        contentTypeBundle == null ? null : ContentType.create(contentTypeBundle);
            }
            if (bundle.containsKey("lineId")) {
                contentRect.lineId = bundle.getInt("lineId");
            }
            if (bundle.containsKey("contentUri")) {
                contentRect.contentUri = bundle.getString("contentUri");
            }
            if (bundle.containsKey("contentGroupIndex")) {
                contentRect.contentGroupIndex = bundle.getInt("contentGroupIndex");
            }
            if (bundle.containsKey("beginChar")) {
                contentRect.beginChar = bundle.getInt("beginChar");
            }
            if (bundle.containsKey("endChar")) {
                contentRect.endChar = bundle.getInt("endChar");
            }
            return contentRect;
        }

        public Bundle writeToBundle() {
            Bundle bundle = new Bundle();
            bundle.putBundle("rect", rect == null ? null : rect.writeToBundle());
            bundle.putString("text", text);
            bundle.putBundle(
                    "contentType", contentType == null ? null : contentType.writeToBundle());
            bundle.putInt("lineId", lineId);
            bundle.putString("contentUri", contentUri);
            bundle.putInt("contentGroupIndex", contentGroupIndex);
            bundle.putInt("beginChar", beginChar);
            bundle.putInt("endChar", endChar);
            return bundle;
        }
    }

    public static final class OnScreenRect {
        public float left;
        public float top;
        public float width;
        public float height;

        public static OnScreenRect create(Bundle bundle) {
            OnScreenRect onScreenRect = new OnScreenRect();
            if (bundle.containsKey("left")) {
                onScreenRect.left = bundle.getFloat("left");
            }
            if (bundle.containsKey("top")) {
                onScreenRect.top = bundle.getFloat("top");
            }
            if (bundle.containsKey("width")) {
                onScreenRect.width = bundle.getFloat("width");
            }
            if (bundle.containsKey("height")) {
                onScreenRect.height = bundle.getFloat("height");
            }
            return onScreenRect;
        }

        public Bundle writeToBundle() {
            Bundle bundle = new Bundle();
            bundle.putFloat("left", left);
            bundle.putFloat("top", top);
            bundle.putFloat("width", width);
            bundle.putFloat("height", height);
            return bundle;
        }
    }

    public static final class Stats {
        public long startTimestampMs;
        public long endTimestampMs;
        public long ocrMs;
        public long ocrDetectionMs;
        public long entityExtractionMs;

        public static Stats create(Bundle bundle) {
            Stats stats = new Stats();
            if (bundle.containsKey("startTimestampMs")) {
                stats.startTimestampMs = bundle.getLong("startTimestampMs");
            }
            if (bundle.containsKey("endTimestampMs")) {
                stats.endTimestampMs = bundle.getLong("endTimestampMs");
            }
            if (bundle.containsKey("ocrMs")) {
                stats.ocrMs = bundle.getLong("ocrMs");
            }
            if (bundle.containsKey("ocrDetectionMs")) {
                stats.ocrDetectionMs = bundle.getLong("ocrDetectionMs");
            }
            if (bundle.containsKey("entityExtractionMs")) {
                stats.entityExtractionMs = bundle.getLong("entityExtractionMs");
            }
            return stats;
        }

        public Bundle writeToBundle() {
            Bundle bundle = new Bundle();
            bundle.putLong("startTimestampMs", startTimestampMs);
            bundle.putLong("endTimestampMs", endTimestampMs);
            bundle.putLong("ocrMs", ocrMs);
            bundle.putLong("ocrDetectionMs", ocrDetectionMs);
            bundle.putLong("entityExtractionMs", entityExtractionMs);
            return bundle;
        }
    }

    /** Stock has no fields left in this type; it only round-trips as an empty Bundle. */
    public static final class DebugInfo {
        public static DebugInfo create(Bundle bundle) {
            return new DebugInfo();
        }

        public Bundle writeToBundle() {
            return new Bundle();
        }
    }

    public static final class ExtrasInfo {
        public boolean containsPendingIntents;
        public boolean containsBitmaps;

        public static ExtrasInfo create(Bundle bundle) {
            ExtrasInfo extrasInfo = new ExtrasInfo();
            if (bundle.containsKey("containsPendingIntents")) {
                extrasInfo.containsPendingIntents = bundle.getBoolean("containsPendingIntents");
            }
            if (bundle.containsKey("containsBitmaps")) {
                extrasInfo.containsBitmaps = bundle.getBoolean("containsBitmaps");
            }
            return extrasInfo;
        }

        public Bundle writeToBundle() {
            Bundle bundle = new Bundle();
            bundle.putBoolean("containsPendingIntents", containsPendingIntents);
            bundle.putBoolean("containsBitmaps", containsBitmaps);
            return bundle;
        }
    }

    public static final class SetupInfo {
        public ErrorCode errorCode;
        // Stock key spelling.
        public String errorMesssage;
        public List<Flag> setupFlags;

        public static SetupInfo create(Bundle bundle) {
            SetupInfo setupInfo = new SetupInfo();
            if (bundle.containsKey("errorCode")) {
                Bundle errorCodeBundle = bundle.getBundle("errorCode");
                setupInfo.errorCode =
                        errorCodeBundle == null ? null : ErrorCode.create(errorCodeBundle);
            }
            if (bundle.containsKey("errorMesssage")) {
                setupInfo.errorMesssage = bundle.getString("errorMesssage");
            }
            if (bundle.containsKey("setupFlags")) {
                ArrayList<Bundle> flagBundles = bundle.getParcelableArrayList("setupFlags");
                if (flagBundles == null) {
                    setupInfo.setupFlags = null;
                } else {
                    setupInfo.setupFlags = new ArrayList<>(flagBundles.size());
                    for (Bundle flagBundle : flagBundles) {
                        setupInfo.setupFlags.add(
                                flagBundle == null ? null : Flag.create(flagBundle));
                    }
                }
            }
            return setupInfo;
        }

        public Bundle writeToBundle() {
            Bundle bundle = new Bundle();
            bundle.putBundle("errorCode", errorCode == null ? null : errorCode.writeToBundle());
            bundle.putString("errorMesssage", errorMesssage);
            if (setupFlags == null) {
                bundle.putParcelableArrayList("setupFlags", null);
            } else {
                ArrayList<Bundle> flagBundles = new ArrayList<>(setupFlags.size());
                for (Flag flag : setupFlags) {
                    flagBundles.add(flag == null ? null : flag.writeToBundle());
                }
                bundle.putParcelableArrayList("setupFlags", flagBundles);
            }
            return bundle;
        }
    }

    public static final class Flag {
        public String name;
        public String value;

        public static Flag create(Bundle bundle) {
            Flag flag = new Flag();
            if (bundle.containsKey("name")) {
                flag.name = bundle.getString("name");
            }
            if (bundle.containsKey("value")) {
                flag.value = bundle.getString("value");
            }
            return flag;
        }

        public Bundle writeToBundle() {
            Bundle bundle = new Bundle();
            bundle.putString("name", name);
            bundle.putString("value", value);
            return bundle;
        }
    }

    public enum ContentType {
        CONTENT_TYPE_UNKNOWN(0),
        CONTENT_TYPE_TEXT(1),
        CONTENT_TYPE_IMAGE(2),
        CONTENT_TYPE_BARCODE(3);

        public final int value;

        ContentType(int value) {
            this.value = value;
        }

        public static ContentType create(Bundle bundle) {
            switch (bundle.getInt("value")) {
                case 0:
                    return CONTENT_TYPE_UNKNOWN;
                case 1:
                    return CONTENT_TYPE_TEXT;
                case 2:
                    return CONTENT_TYPE_IMAGE;
                case 3:
                    return CONTENT_TYPE_BARCODE;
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

    public enum ErrorCode {
        ERROR_CODE_SUCCESS(0),
        ERROR_CODE_UNKNOWN_ERROR(1),
        ERROR_CODE_TIMEOUT(2),
        ERROR_CODE_NO_SCREEN_CONTENT(3),
        ERROR_CODE_NO_SUPPORTED_LOCALES(4);

        public final int value;

        ErrorCode(int value) {
            this.value = value;
        }

        public static ErrorCode create(Bundle bundle) {
            switch (bundle.getInt("value")) {
                case 0:
                    return ERROR_CODE_SUCCESS;
                case 1:
                    return ERROR_CODE_UNKNOWN_ERROR;
                case 2:
                    return ERROR_CODE_TIMEOUT;
                case 3:
                    return ERROR_CODE_NO_SCREEN_CONTENT;
                case 4:
                    return ERROR_CODE_NO_SUPPORTED_LOCALES;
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

    public enum IntentParamType {
        INTENT_PARAM_TYPE_UNKNOWN(0),
        INTENT_PARAM_TYPE_STRING(1),
        INTENT_PARAM_TYPE_INT(2),
        INTENT_PARAM_TYPE_FLOAT(3),
        INTENT_PARAM_TYPE_LONG(4),
        INTENT_PARAM_TYPE_INTENT(5),
        INTENT_PARAM_TYPE_CONTENT_URI(6),
        INTENT_PARAM_TYPE_BOOL(7);

        public final int value;

        IntentParamType(int value) {
            this.value = value;
        }

        public static IntentParamType create(Bundle bundle) {
            switch (bundle.getInt("value")) {
                case 0:
                    return INTENT_PARAM_TYPE_UNKNOWN;
                case 1:
                    return INTENT_PARAM_TYPE_STRING;
                case 2:
                    return INTENT_PARAM_TYPE_INT;
                case 3:
                    return INTENT_PARAM_TYPE_FLOAT;
                case 4:
                    return INTENT_PARAM_TYPE_LONG;
                case 5:
                    return INTENT_PARAM_TYPE_INTENT;
                case 6:
                    return INTENT_PARAM_TYPE_CONTENT_URI;
                case 7:
                    return INTENT_PARAM_TYPE_BOOL;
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

    public enum IntentType {
        DEFAULT(0),
        COPY_TEXT(1),
        SHARE_IMAGE(2),
        LENS(3),
        SAVE(4),
        COPY_IMAGE(5),
        SMART_REC(6),
        IMAGE_SEARCH(7),
        WIFI_CONNECT(8),
        FEEDBACK_MSG(9);

        public final int value;

        IntentType(int value) {
            this.value = value;
        }

        public static IntentType create(Bundle bundle) {
            switch (bundle.getInt("value")) {
                case 0:
                    return DEFAULT;
                case 1:
                    return COPY_TEXT;
                case 2:
                    return SHARE_IMAGE;
                case 3:
                    return LENS;
                case 4:
                    return SAVE;
                case 5:
                    return COPY_IMAGE;
                case 6:
                    return SMART_REC;
                case 7:
                    return IMAGE_SEARCH;
                case 8:
                    return WIFI_CONNECT;
                case 9:
                    return FEEDBACK_MSG;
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

    public enum InteractionType {
        UNKNOWN(0),
        LONG_PRESS(1),
        GLEAM(2),
        CHIP(3),
        GLEAM_CHIP(4),
        SCREENSHOT_NOTIFICATION(5),
        SELECT_MODE(6),
        SETUP(7),
        COMPOSE(8),
        OCR_SMART_REPLY(9),
        PIXEL_SEARCH(10),
        OVERVIEW_SHARING(11),
        QUICK_SHARE(12);

        public final int value;

        InteractionType(int value) {
            this.value = value;
        }

        public static InteractionType create(Bundle bundle) {
            switch (bundle.getInt("value")) {
                case 0:
                    return UNKNOWN;
                case 1:
                    return LONG_PRESS;
                case 2:
                    return GLEAM;
                case 3:
                    return CHIP;
                case 4:
                    return GLEAM_CHIP;
                case 5:
                    return SCREENSHOT_NOTIFICATION;
                case 6:
                    return SELECT_MODE;
                case 7:
                    return SETUP;
                case 8:
                    return COMPOSE;
                case 9:
                    return OCR_SMART_REPLY;
                case 10:
                    return PIXEL_SEARCH;
                case 11:
                    return OVERVIEW_SHARING;
                case 12:
                    return QUICK_SHARE;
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
