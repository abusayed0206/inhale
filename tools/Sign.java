// Sign through the SDK engine to avoid the CLI's page padding.
import com.android.apksig.DefaultApkSignerEngine;
import com.android.apksig.util.DataSources;
import java.io.File;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.nio.file.Files;
import java.nio.file.Path;
import java.security.KeyStore;
import java.security.PrivateKey;
import java.security.cert.X509Certificate;
import java.util.List;

// Use apksigner's unpadded signing API. Its CLI adds up to 4095 bytes
// before the signing block, covered by the signature and impossible to trim.
class Sign {
    public static void main(String[] args) throws Exception {
        char[] password = System.getenv("APK_KEYSTORE_PASSWORD").toCharArray();
        String alias = System.getenv("APK_KEY_ALIAS");
        KeyStore store = KeyStore.getInstance(new File(args[0]), password);
        var signer = new DefaultApkSignerEngine.SignerConfig.Builder("Inhale",
                (PrivateKey) store.getKey(alias, password),
                List.of((X509Certificate) store.getCertificate(alias))).build();
        var engine = new DefaultApkSignerEngine.Builder(List.of(signer), 24)
                .setV1SigningEnabled(false).setV2SigningEnabled(true)
                .setV3SigningEnabled(false).setDebuggableApkPermitted(true).build();

        // zipalign input is a classic ZIP with no comment.
        byte[] bytes = Files.readAllBytes(Path.of(args[1]));
        var zip = ByteBuffer.wrap(bytes).order(ByteOrder.LITTLE_ENDIAN);
        int eocd = bytes.length - 22;
        if (zip.getInt(eocd) != 0x06054b50 || zip.getShort(eocd + 20) != 0)
            throw new IllegalArgumentException("Expected uncommented ZIP");
        int directory = zip.getInt(eocd + 16);
        var input = DataSources.asDataSource(zip);
        var request = engine.outputZipSections(input.slice(0, directory),
                input.slice(directory, eocd - directory), input.slice(eocd, 22));
        byte[] block = request.getApkSigningBlock();
        zip.putInt(eocd + 16, directory + block.length);
        try (var output = Files.newOutputStream(Path.of(args[2]))) {
            output.write(bytes, 0, directory);
            output.write(block);
            output.write(bytes, directory, bytes.length - directory);
        }
        request.done();
        engine.outputDone();
        engine.close();
    }
}
