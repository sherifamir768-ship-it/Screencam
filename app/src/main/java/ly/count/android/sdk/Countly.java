package ly.count.android.sdk;
import android.app.Activity;
import android.content.Context;
public class Countly {
    private static final Countly INSTANCE = new Countly();
    public static Countly sharedInstance() { return INSTANCE; }
    public Countly init(Context ctx, String url, String key, String devId, DeviceId.Type type, int retries, Object a, Object b, Object c, Object d) { return this; }
    public Countly setHttpPostForced(boolean v) { return this; }
    public Countly enableParameterTamperingProtection(String s) { return this; }
    public Countly enableCrashReporting() { return this; }
    public Countly setStarRatingDisableAskingForEachAppVersion(boolean v) { return this; }
    public Countly setViewTracking(boolean v) { return this; }
    public Countly setIfStarRatingShownAutomatically(boolean v) { return this; }
    public void onStart(Activity a) {}
    public boolean hasBeenCalledOnStart() { return false; }
    public void onStop() {}
}
