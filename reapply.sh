sed -i 's/int appWidgetId, @NonNull AppWidgetProviderInfo info, int requestCode/int appWidgetId, @NonNull AppWidgetProviderInfo info, int requestCode, @androidx.annotation.Nullable android.os.Bundle options/g' src/com/android/launcher3/widget/LauncherWidgetHolder.java

sed -i 's/\/\/ intent.putExtra(AppWidgetManager.EXTRA_APPWIDGET_OPTIONS, options);/if (options != null) {\n            intent.putExtra(AppWidgetManager.EXTRA_APPWIDGET_OPTIONS, options);\n        }/g' src/com/android/launcher3/widget/LauncherWidgetHolder.java

sed -i 's/\/\/ TODO: we need to make sure that this accounts for the options bundle.//g' src/com/android/launcher3/widget/LauncherWidgetHolder.java

sed -i 's/import com.android.launcher3.util.PendingRequestArgs;/import com.android.launcher3.util.PendingRequestArgs;\nimport com.android.launcher3.widget.util.WidgetSizes;/g' src/com/android/launcher3/widget/WidgetAddFlowHandler.java

sed -i 's/startBindFlow(launcher, appWidgetId, mProviderInfo, requestCode)/startBindFlow(launcher, appWidgetId, mProviderInfo, requestCode, WidgetSizes.getWidgetSizeOptions(launcher, mProviderInfo.provider, info.spanX, info.spanY))/g' src/com/android/launcher3/widget/WidgetAddFlowHandler.java

sed -i 's/mRequest.getAppWidgetProviderInfo(this), REQUEST_BIND_APPWIDGET);/mRequest.getAppWidgetProviderInfo(this), REQUEST_BIND_APPWIDGET, mWidgetOptions);/g' src/com/android/launcher3/dragndrop/AddItemActivity.java

sed -i 's/startBindFlow(launcher, appWidgetInfo.appWidgetId, providerInfo, requestCode)/startBindFlow(launcher, appWidgetInfo.appWidgetId, providerInfo, requestCode, any())/g' tests/multivalentTests/src/com/android/launcher3/widget/WidgetAddFlowHandlerTest.kt
