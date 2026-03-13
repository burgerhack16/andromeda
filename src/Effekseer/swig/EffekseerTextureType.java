package Effekseer.swig;

public final class EffekseerTextureType {
    public static final EffekseerTextureType Color = new EffekseerTextureType("Color");
    public static final EffekseerTextureType Normal = new EffekseerTextureType("Normal");
    public static final EffekseerTextureType Distortion = new EffekseerTextureType("Distortion");
    private static EffekseerTextureType[] swigValues = new EffekseerTextureType[]{Color, Normal, Distortion};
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

    public static EffekseerTextureType swigToEnum(int swigValue) {
        if (swigValue < swigValues.length && swigValue >= 0 && swigValues[swigValue].swigValue == swigValue) {
            return swigValues[swigValue];
        } else {
            for (int i = 0; i < swigValues.length; i++) {
                if (swigValues[i].swigValue == swigValue) {
                    return swigValues[i];
                }
            }

            throw new IllegalArgumentException("No enum " + EffekseerTextureType.class + " with value " + swigValue);
        }
    }

    private EffekseerTextureType(String swigName) {
        this.swigName = swigName;
        this.swigValue = swigNext++;
    }

    private EffekseerTextureType(String swigName, int swigValue) {
        this.swigName = swigName;
        this.swigValue = swigValue;
        swigNext = swigValue + 1;
    }

    private EffekseerTextureType(String swigName, EffekseerTextureType swigEnum) {
        this.swigName = swigName;
        this.swigValue = swigEnum.swigValue;
        swigNext = this.swigValue + 1;
    }
}
