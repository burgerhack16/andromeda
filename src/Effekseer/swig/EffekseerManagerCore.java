package Effekseer.swig;

public class EffekseerManagerCore {
    private transient long swigCPtr;
    protected transient boolean swigCMemOwn;

    protected EffekseerManagerCore(long cPtr, boolean cMemoryOwn) {
        this.swigCMemOwn = cMemoryOwn;
        this.swigCPtr = cPtr;
    }

    protected static long getCPtr(EffekseerManagerCore obj) {
        return obj == null ? 0L : obj.swigCPtr;
    }

    protected static long swigRelease(EffekseerManagerCore obj) {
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
                EffekseerCoreJNI.delete_EffekseerManagerCore(this.swigCPtr);
            }

            this.swigCPtr = 0L;
        }
    }

    public EffekseerManagerCore() {
        this(EffekseerCoreJNI.new_EffekseerManagerCore(), true);
    }

    public boolean Initialize(int spriteMaxCount, boolean srgbMode) {
        return EffekseerCoreJNI.EffekseerManagerCore_Initialize__SWIG_0(this.swigCPtr, this, spriteMaxCount, srgbMode);
    }

    public boolean Initialize(int spriteMaxCount) {
        return EffekseerCoreJNI.EffekseerManagerCore_Initialize__SWIG_1(this.swigCPtr, this, spriteMaxCount);
    }

    public void Update(float deltaFrames) {
        EffekseerCoreJNI.EffekseerManagerCore_Update(this.swigCPtr, this, deltaFrames);
    }

    public void BeginUpdate() {
        EffekseerCoreJNI.EffekseerManagerCore_BeginUpdate(this.swigCPtr, this);
    }

    public void EndUpdate() {
        EffekseerCoreJNI.EffekseerManagerCore_EndUpdate(this.swigCPtr, this);
    }

    public void UpdateHandleToMoveToFrame(int handle, float v) {
        EffekseerCoreJNI.EffekseerManagerCore_UpdateHandleToMoveToFrame(this.swigCPtr, this, handle, v);
    }

    public int Play(EffekseerEffectCore effect) {
        return EffekseerCoreJNI.EffekseerManagerCore_Play(this.swigCPtr, this, EffekseerEffectCore.getCPtr(effect), effect);
    }

    public void StopAllEffects() {
        EffekseerCoreJNI.EffekseerManagerCore_StopAllEffects(this.swigCPtr, this);
    }

    public void Stop(int handle) {
        EffekseerCoreJNI.EffekseerManagerCore_Stop(this.swigCPtr, this, handle);
    }

    public void SetPaused(int handle, boolean v) {
        EffekseerCoreJNI.EffekseerManagerCore_SetPaused(this.swigCPtr, this, handle, v);
    }

    public void SetShown(int handle, boolean v) {
        EffekseerCoreJNI.EffekseerManagerCore_SetShown(this.swigCPtr, this, handle, v);
    }

    public void SendTrigger(int handle, int index) {
        EffekseerCoreJNI.EffekseerManagerCore_SendTrigger(this.swigCPtr, this, handle, index);
    }

    public void SetEffectPosition(int handle, float x, float y, float z) {
        EffekseerCoreJNI.EffekseerManagerCore_SetEffectPosition(this.swigCPtr, this, handle, x, y, z);
    }

    public void SetEffectRotation(int handle, float x, float y, float z) {
        EffekseerCoreJNI.EffekseerManagerCore_SetEffectRotation(this.swigCPtr, this, handle, x, y, z);
    }

    public void SetEffectScale(int handle, float x, float y, float z) {
        EffekseerCoreJNI.EffekseerManagerCore_SetEffectScale(this.swigCPtr, this, handle, x, y, z);
    }

    public void SetLayerParameter(int layer, float viewerPosX, float viewerPosY, float viewerPosZ, float distanceBias) {
        EffekseerCoreJNI.EffekseerManagerCore_SetLayerParameter(this.swigCPtr, this, layer, viewerPosX, viewerPosY, viewerPosZ, distanceBias);
    }

    public void SetEffectTransformMatrix(
        int handle, float v0, float v1, float v2, float v3, float v4, float v5, float v6, float v7, float v8, float v9, float v10, float v11
    ) {
        EffekseerCoreJNI.EffekseerManagerCore_SetEffectTransformMatrix(this.swigCPtr, this, handle, v0, v1, v2, v3, v4, v5, v6, v7, v8, v9, v10, v11);
    }

    public void SetEffectTransformBaseMatrix(
        int handle, float v0, float v1, float v2, float v3, float v4, float v5, float v6, float v7, float v8, float v9, float v10, float v11
    ) {
        EffekseerCoreJNI.EffekseerManagerCore_SetEffectTransformBaseMatrix(this.swigCPtr, this, handle, v0, v1, v2, v3, v4, v5, v6, v7, v8, v9, v10, v11);
    }

    public void DrawBack(int layer) {
        EffekseerCoreJNI.EffekseerManagerCore_DrawBack__SWIG_0(this.swigCPtr, this, layer);
    }

    public void DrawBack() {
        EffekseerCoreJNI.EffekseerManagerCore_DrawBack__SWIG_1(this.swigCPtr, this);
    }

    public void DrawFront(int layer) {
        EffekseerCoreJNI.EffekseerManagerCore_DrawFront__SWIG_0(this.swigCPtr, this, layer);
    }

    public void DrawFront() {
        EffekseerCoreJNI.EffekseerManagerCore_DrawFront__SWIG_1(this.swigCPtr, this);
    }

    public void SetLayer(int handle, int layer) {
        EffekseerCoreJNI.EffekseerManagerCore_SetLayer(this.swigCPtr, this, handle, layer);
    }

    public void SetCameraParameter(float frontX, float frontY, float frontZ, float posX, float posY, float posZ) {
        EffekseerCoreJNI.EffekseerManagerCore_SetCameraParameter(this.swigCPtr, this, frontX, frontY, frontZ, posX, posY, posZ);
    }

    public void SetProjectionMatrix(
        float v0,
        float v1,
        float v2,
        float v3,
        float v4,
        float v5,
        float v6,
        float v7,
        float v8,
        float v9,
        float v10,
        float v11,
        float v12,
        float v13,
        float v14,
        float v15
    ) {
        EffekseerCoreJNI.EffekseerManagerCore_SetProjectionMatrix(this.swigCPtr, this, v0, v1, v2, v3, v4, v5, v6, v7, v8, v9, v10, v11, v12, v13, v14, v15);
    }

    public void SetCameraMatrix(
        float v0,
        float v1,
        float v2,
        float v3,
        float v4,
        float v5,
        float v6,
        float v7,
        float v8,
        float v9,
        float v10,
        float v11,
        float v12,
        float v13,
        float v14,
        float v15
    ) {
        EffekseerCoreJNI.EffekseerManagerCore_SetCameraMatrix(this.swigCPtr, this, v0, v1, v2, v3, v4, v5, v6, v7, v8, v9, v10, v11, v12, v13, v14, v15);
    }

    public boolean Exists(int handle) {
        return EffekseerCoreJNI.EffekseerManagerCore_Exists(this.swigCPtr, this, handle);
    }

    public void SetViewProjectionMatrixWithSimpleWindow(int windowWidth, int windowHeight) {
        EffekseerCoreJNI.EffekseerManagerCore_SetViewProjectionMatrixWithSimpleWindow(this.swigCPtr, this, windowWidth, windowHeight);
    }

    public void SetDynamicInput(int handle, int index, float value) {
        EffekseerCoreJNI.EffekseerManagerCore_SetDynamicInput(this.swigCPtr, this, handle, index, value);
    }

    public float GetDynamicInput(int handle, int index) {
        return EffekseerCoreJNI.EffekseerManagerCore_GetDynamicInput(this.swigCPtr, this, handle, index);
    }

    public void LaunchWorkerThreads(int n) {
        EffekseerCoreJNI.EffekseerManagerCore_LaunchWorkerThreads(this.swigCPtr, this, n);
    }

    public void SetBackground(long glid, boolean hasMipmap) {
        EffekseerCoreJNI.EffekseerManagerCore_SetBackground(this.swigCPtr, this, glid, hasMipmap);
    }

    public void UnsetBackground() {
        EffekseerCoreJNI.EffekseerManagerCore_UnsetBackground(this.swigCPtr, this);
    }

    public void SetDepth(long glid, boolean hasMipmap) {
        EffekseerCoreJNI.EffekseerManagerCore_SetDepth(this.swigCPtr, this, glid, hasMipmap);
    }

    public void UnsetDepth() {
        EffekseerCoreJNI.EffekseerManagerCore_UnsetDepth(this.swigCPtr, this);
    }

    public int GetInstanceCount(int handle) {
        return EffekseerCoreJNI.EffekseerManagerCore_GetInstanceCount(this.swigCPtr, this, handle);
    }

    public int GetTotalInstanceCount() {
        return EffekseerCoreJNI.EffekseerManagerCore_GetTotalInstanceCount(this.swigCPtr, this);
    }
}
