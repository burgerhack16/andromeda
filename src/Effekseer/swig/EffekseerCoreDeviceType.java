package Effekseer.swig;

public final class EffekseerCoreDeviceType {
    public static final EffekseerCoreDeviceType Unknown = new EffekseerCoreDeviceType("Unknown");
    public static final EffekseerCoreDeviceType OpenGL = new EffekseerCoreDeviceType("OpenGL");
    public static final EffekseerCoreDeviceType DirectX9 = new EffekseerCoreDeviceType("DirectX9");
    public static final EffekseerCoreDeviceType DirectX11 = new EffekseerCoreDeviceType("DirectX11");
    private static EffekseerCoreDeviceType[] swigValues = new EffekseerCoreDeviceType[]{Unknown, OpenGL, DirectX9, DirectX11};
    private static int swigNext = 0;
    private final int swigValue;
    private final String swigName;

    public final int swigValue() {
        return this.swigValue;
    }

    @Override
    public String toString() {
        return this.swigName;
    }

    public static EffekseerCoreDeviceType swigToEnum(int swigValue) {
        if (swigValue < swigValues.length && swigValue >= 0 && swigValues[swigValue].swigValue == swigValue) {
            return swigValues[swigValue];
        } else {
            for (int i = 0; i < swigValues.length; i++) {
                if (swigValues[i].swigValue == swigValue) {
                    return swigValues[i];
                }
            }

            throw new IllegalArgumentException("No enum " + EffekseerCoreDeviceType.class + " with value " + swigValue);
        }
    }

    private EffekseerCoreDeviceType(String swigName) {
        this.swigName = swigName;
        this.swigValue = swigNext++;
    }

    private EffekseerCoreDeviceType(String swigName, int swigValue) {
        this.swigName = swigName;
        this.swigValue = swigValue;
        swigNext = swigValue + 1;
    }

    private EffekseerCoreDeviceType(String swigName, EffekseerCoreDeviceType swigEnum) {
        this.swigName = swigName;
        this.swigValue = swigEnum.swigValue;
        swigNext = this.swigValue + 1;
    }
}
