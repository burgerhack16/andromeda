package base.client.effekseer.installer;

import Effekseer.swig.EffekseerBackendCore;
import Effekseer.swig.EffekseerManagerCore;
import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.file.Files;
import net.minecraft.util.Util;
import net.minecraft.util.Identifier;
import net.minecraft.client.MinecraftClient;
import net.minecraft.resource.Resource;
import net.minecraft.resource.ResourceFactory;

public class LoadNatives {
    public final File nativesDir = new File("effekser_natives");
    private EffekseerManagerCore effekseerManagerCore;

    public LoadNatives() {
    }

    public void init() {
        ResourceFactory resourceProvider = MinecraftClient.getInstance().getResourceManager();
        if (resourceProvider == null) {
            System.err.println("ResourceProvider is null! Minecraft client not fully initialized?");
        } else if (!this.nativesDir.exists() && !this.nativesDir.mkdirs()) {
            System.err.println("Failed to create natives directory: " + this.nativesDir.getAbsolutePath());
        } else {
            String extension = switch (Util.getOperatingSystem()) {
                case WINDOWS -> ".dll";
                case LINUX -> ".so";
                case OSX -> ".dylib";
                default -> {
                    System.err.println("Unsupported platform: " + Util.getOperatingSystem());
                    yield "";
                }
            };
            if (!extension.isEmpty()) {
                String libraryFileName = "libEffekseerNativeForJava" + extension;
                File targetFile = new File(this.nativesDir, libraryFileName);
                if (!targetFile.exists()) {
                    try {
                        this.extractNativeLibrary(libraryFileName, targetFile, resourceProvider);
                    } catch (IOException var7) {
                        System.err.println("Native extraction failed:");
                        var7.printStackTrace();
                        return;
                    }
                }

                try {
                    //System.load(targetFile.getAbsolutePath());
                } catch (UnsatisfiedLinkError var6) {
                    System.err.println("Failed to load native library:");
                    var6.printStackTrace();
                    return;
                }

                if (!EffekseerBackendCore.InitializeWithOpenGL()) {
                    System.err.println("Effekseer OpenGL backend failed to initialize");
                } else {
                    this.effekseerManagerCore = new EffekseerManagerCore();
                    if (!this.effekseerManagerCore.Initialize(8000)) {
                        System.err.println("Effekseer manager failed to initialize");
                    } else {
                        System.out.println("Effekseer initialized successfully with 8000 instances");
                    }
                }
            }
        }
    }

    private void extractNativeLibrary(String fileName, File targetFile, ResourceFactory resourceProvider) throws IOException {
        Identifier location = new Identifier("effekser", fileName);
        System.out.println("Looking for native resource at: " + location);

        try {
            Resource resource = resourceProvider.getResourceOrThrow(location);

            try (
                InputStream in = resource.getInputStream();
                OutputStream out = Files.newOutputStream(targetFile.toPath());
            ) {
                byte[] buffer = new byte[8192];

                int bytesRead;
                while ((bytesRead = in.read(buffer)) != -1) {
                    out.write(buffer, 0, bytesRead);
                }
            }
        } catch (IOException var14) {
            throw new IOException("Failed to extract native library: " + location, var14);
        }
    }

    public EffekseerManagerCore getEffekseerManagerCore() {
        return this.effekseerManagerCore;
    }
}
