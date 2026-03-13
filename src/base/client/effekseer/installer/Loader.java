package base.client.effekseer.installer;

import Effekseer.swig.EffekseerEffectCore;
import Effekseer.swig.EffekseerTextureType;
import com.mojang.text2speech.Narrator;
import java.io.IOException;
import java.io.InputStream;
import java.util.Optional;
import net.minecraft.util.Identifier;
import net.minecraft.resource.Resource;
import net.minecraft.resource.ResourceFactory;

public class Loader {
    public Loader() {
    }

    public static EffekseerEffectCore loadEffect(String effectName, float magnification, ResourceFactory resourceProvider) {
        Identifier effectLocation = new Identifier("effekser", "particles/" + effectName);

        try {
            Resource resource = resourceProvider.getResourceOrThrow(effectLocation);

            EffekseerEffectCore var24;
            try (InputStream is = resource.getInputStream()) {
                byte[] bytes = is.readAllBytes();
                EffekseerEffectCore effectCore = new EffekseerEffectCore();
                if (!effectCore.Load(bytes, bytes.length, magnification)) {
                    Narrator.LOGGER.error("Failed to load effect: {}", effectLocation);
                    return null;
                }

                EffekseerTextureType[] textureTypes = new EffekseerTextureType[]{
                    EffekseerTextureType.Color, EffekseerTextureType.Normal, EffekseerTextureType.Distortion
                };

                for (EffekseerTextureType type : textureTypes) {
                    EffekseerTextureType textureType = type;

                    for (int idx = 0; idx < effectCore.GetTextureCount(textureType); idx++) {
                        int textureIndex = idx;
                        String texturePath = effectCore.GetTexturePath(textureIndex, textureType);
                        Identifier textureLocation = resolveRelativePath(effectLocation, texturePath);
                        loadResourceBytes(textureLocation, resourceProvider)
                            .ifPresent(bytes1 -> effectCore.LoadTexture(bytes1, bytes1.length, textureIndex, textureType));
                    }
                }

                for (int idx = 0; idx < effectCore.GetModelCount(); idx++) {
                    int modelIndex = idx;
                    String modelPath = effectCore.GetModelPath(modelIndex);
                    Identifier modelLocation = resolveRelativePath(effectLocation, modelPath);
                    loadResourceBytes(modelLocation, resourceProvider).ifPresent(bytes1 -> effectCore.LoadModel(bytes1, bytes1.length, modelIndex));
                }

                for (int idx = 0; idx < effectCore.GetMaterialCount(); idx++) {
                    int materialIndex = idx;
                    String materialPath = effectCore.GetMaterialPath(materialIndex);
                    Identifier materialLocation = resolveRelativePath(effectLocation, materialPath);
                    loadResourceBytes(materialLocation, resourceProvider).ifPresent(bytes1 -> effectCore.LoadMaterial(bytes1, bytes1.length, materialIndex));
                }

                var24 = effectCore;
            }

            return var24;
        } catch (Exception var20) {
            Narrator.LOGGER.error("Error loading effect {}: {}", effectLocation, var20.getMessage());
            return null;
        }
    }

    private static Optional<byte[]> loadResourceBytes(Identifier location, ResourceFactory resourceProvider) {
        try {
            Resource resource = resourceProvider.getResourceOrThrow(location);

            Optional var4;
            try (InputStream is = resource.getInputStream()) {
                var4 = Optional.of(is.readAllBytes());
            }

            return var4;
        } catch (IOException var8) {
            System.out.println("Error loading resource " + location + ": " + var8.getMessage());
            return Optional.empty();
        }
    }

    private static Identifier resolveRelativePath(Identifier baseLocation, String relativePath) {
        String namespace = baseLocation.getNamespace();
        String basePath = baseLocation.getPath();
        int lastSlash = basePath.lastIndexOf(47);
        String parentPath = lastSlash > 0 ? basePath.substring(0, lastSlash) : "";
        String newPath = parentPath.isEmpty() ? relativePath : parentPath + "/" + relativePath;
        return new Identifier(namespace, newPath);
    }
}
