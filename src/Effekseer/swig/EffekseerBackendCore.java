package Effekseer.swig;

public class EffekseerBackendCore {
    private transient long swigCPtr;
    protected transient boolean swigCMemOwn;

    protected EffekseerBackendCore(long cPtr, boolean cMemoryOwn) {
        this.swigCMemOwn = cMemoryOwn;
        this.swigCPtr = cPtr;
    }

    protected static long getCPtr(EffekseerBackendCore obj) {
        return obj == null ? 0L : obj.swigCPtr;
    }

    protected static long swigRelease(EffekseerBackendCore obj) {
        long ptr = 0L;
        if (obj != null) {
            if (!obj.swigCMemOwn) {
                throw new RuntimeException("Cannot release ownership as memory is not owned");
            }

            ptr = obj.swigCPtr;
            obj.swigCMemOwn = false;
            obj.delete();
        }

        return ptr;
    }

    @Override
    protected void finalize() {
        this.delete();
    }

    public synchronized void delete() {
        if (this.swigCPtr != 0L) {
            if (this.swigCMemOwn) {
                this.swigCMemOwn = false;
                EffekseerCoreJNI.delete_EffekseerBackendCore(this.swigCPtr);
            }

            this.swigCPtr = 0L;
        }
    }

    public EffekseerBackendCore() {
        this(EffekseerCoreJNI.new_EffekseerBackendCore(), true);
    }

    public static EffekseerCoreDeviceType GetDevice() {
        return EffekseerCoreDeviceType.swigToEnum(EffekseerCoreJNI.EffekseerBackendCore_GetDevice());
    }

    public static boolean InitializeWithOpenGL() {
        return EffekseerCoreJNI.EffekseerBackendCore_InitializeWithOpenGL();
    }

    public static void Terminate() {
        EffekseerCoreJNI.EffekseerBackendCore_Terminate();
    }
}
