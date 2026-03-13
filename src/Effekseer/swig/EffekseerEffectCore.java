package Effekseer.swig;

public class EffekseerEffectCore {
    private transient long swigCPtr;
    protected transient boolean swigCMemOwn;

    protected EffekseerEffectCore(long cPtr, boolean cMemoryOwn) {
        this.swigCMemOwn = cMemoryOwn;
        this.swigCPtr = cPtr;
    }

    protected static long getCPtr(EffekseerEffectCore obj) {
        return obj == null ? 0L : obj.swigCPtr;
    }

    protected static long swigRelease(EffekseerEffectCore obj) {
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
                EffekseerCoreJNI.delete_EffekseerEffectCore(this.swigCPtr);
            }

            this.swigCPtr = 0L;
        }
    }

    public EffekseerEffectCore() {
        this(EffekseerCoreJNI.new_EffekseerEffectCore(), true);
    }

    public boolean Load(byte[] data, int len, float magnification) {
        return EffekseerCoreJNI.EffekseerEffectCore_Load(this.swigCPtr, this, data, len, magnification);
    }

    public String GetTexturePath(int index, EffekseerTextureType type) {
        return EffekseerCoreJNI.EffekseerEffectCore_GetTexturePath(this.swigCPtr, this, index, type.swigValue());
    }

    public int GetTextureCount(EffekseerTextureType type) {
        return EffekseerCoreJNI.EffekseerEffectCore_GetTextureCount(this.swigCPtr, this, type.swigValue());
    }

    public boolean LoadTexture(byte[] data, int len, int index, EffekseerTextureType type) {
        return EffekseerCoreJNI.EffekseerEffectCore_LoadTexture(this.swigCPtr, this, data, len, index, type.swigValue());
    }

    public boolean HasTextureLoaded(int index, EffekseerTextureType type) {
        return EffekseerCoreJNI.EffekseerEffectCore_HasTextureLoaded(this.swigCPtr, this, index, type.swigValue());
    }

    public String GetModelPath(int index) {
        return EffekseerCoreJNI.EffekseerEffectCore_GetModelPath(this.swigCPtr, this, index);
    }

    public int GetModelCount() {
        return EffekseerCoreJNI.EffekseerEffectCore_GetModelCount(this.swigCPtr, this);
    }

    public boolean LoadModel(byte[] data, int len, int index) {
        return EffekseerCoreJNI.EffekseerEffectCore_LoadModel(this.swigCPtr, this, data, len, index);
    }

    public boolean HasModelLoaded(int index) {
        return EffekseerCoreJNI.EffekseerEffectCore_HasModelLoaded(this.swigCPtr, this, index);
    }

    public String GetMaterialPath(int index) {
        return EffekseerCoreJNI.EffekseerEffectCore_GetMaterialPath(this.swigCPtr, this, index);
    }

    public int GetMaterialCount() {
        return EffekseerCoreJNI.EffekseerEffectCore_GetMaterialCount(this.swigCPtr, this);
    }

    public boolean LoadMaterial(byte[] data, int len, int index) {
        return EffekseerCoreJNI.EffekseerEffectCore_LoadMaterial(this.swigCPtr, this, data, len, index);
    }

    public String GetCurvePath(int index) {
        return EffekseerCoreJNI.EffekseerEffectCore_GetCurvePath(this.swigCPtr, this, index);
    }

    public boolean HasMaterialLoaded(int index) {
        return EffekseerCoreJNI.EffekseerEffectCore_HasMaterialLoaded(this.swigCPtr, this, index);
    }

    public int GetCurveCount() {
        return EffekseerCoreJNI.EffekseerEffectCore_GetCurveCount(this.swigCPtr, this);
    }

    public boolean LoadCurve(byte[] data, int len, int index) {
        return EffekseerCoreJNI.EffekseerEffectCore_LoadCurve(this.swigCPtr, this, data, len, index);
    }

    public boolean HasCurveLoaded(int index) {
        return EffekseerCoreJNI.EffekseerEffectCore_HasCurveLoaded(this.swigCPtr, this, index);
    }

    public int GetTermMax() {
        return EffekseerCoreJNI.EffekseerEffectCore_GetTermMax(this.swigCPtr, this);
    }

    public int GetTermMin() {
        return EffekseerCoreJNI.EffekseerEffectCore_GetTermMin(this.swigCPtr, this);
    }
}
