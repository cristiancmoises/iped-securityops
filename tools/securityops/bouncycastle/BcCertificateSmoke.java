import java.io.*;
import java.math.BigInteger;
import java.nio.charset.StandardCharsets;
import java.security.*;
import java.security.cert.*;
import java.util.*;
import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import org.bouncycastle.asn1.*;
import org.bouncycastle.asn1.x500.X500Name;
import org.bouncycastle.asn1.x509.*;
import org.bouncycastle.cert.*;
import org.bouncycastle.cert.jcajce.*;
import org.bouncycastle.cms.*;
import org.bouncycastle.cms.jcajce.*;
import org.bouncycastle.crypto.digests.SHA256Digest;
import org.bouncycastle.crypto.macs.HMac;
import org.bouncycastle.crypto.params.KeyParameter;
import org.bouncycastle.jce.provider.BouncyCastleProvider;
import org.bouncycastle.openssl.jcajce.JcaPEMWriter;
import org.bouncycastle.operator.ContentSigner;
import org.bouncycastle.operator.jcajce.*;
import org.apache.tika.metadata.Metadata;
import org.apache.tika.parser.ParseContext;
import org.apache.tika.sax.BodyContentHandler;
import iped.parsers.security.CertificateParser;
import iped.engine.task.regex.validator.crypto.EthereumAddressValidatorService;

public final class BcCertificateSmoke {
    private static void require(boolean passed, String message) {
        if (!passed) throw new AssertionError(message);
    }
    private static byte[] sha(byte[] b) throws Exception {
        return MessageDigest.getInstance("SHA-256").digest(b);
    }
    private static void parser(byte[] input, String type, String marker) throws Exception {
        byte[] before = sha(input);
        Metadata meta = new Metadata();
        meta.set("Indexer-Content-Type", type);
        BodyContentHandler body = new BodyContentHandler(-1);
        new CertificateParser().parse(new ByteArrayInputStream(input), body, meta, new ParseContext());
        require(meta.get(CertificateParser.SUBJECT).contains("IPED Synthetic"), "subject");
        require(body.toString().contains(marker), "otherName value: " + type + " " + body);
        require(!body.toString().contains(CertificateParser.NOALTNAMES), "contradictory absence claim");
        require(Arrays.equals(before, sha(input)), "input SHA-256");
        System.out.println("BC_IPED_CERTIFICATE_PARSE_PASS " + type);
    }
    private static X509CertificateHolder certificate(KeyPair kp, boolean nested, String marker) throws Exception {
        X500Name name = new X500Name("CN=IPED Synthetic");
        X509v3CertificateBuilder b = new JcaX509v3CertificateBuilder(name, BigInteger.valueOf(nested ? 2 : 1),
                new Date(1767225600000L), new Date(1893456000000L), name, kp.getPublic());
        ASN1Encodable value = new DERUTF8String(marker);
        if (nested) value = new DERTaggedObject(true, 0, value);
        b.addExtension(org.bouncycastle.asn1.x509.Extension.subjectAlternativeName, false,
                new GeneralNames(new GeneralName(GeneralName.otherName,
                        new OtherName(new ASN1ObjectIdentifier("1.3.6.1.4.1.55555.1"), value))));
        ContentSigner signer = new JcaContentSignerBuilder("SHA256withRSA").setProvider("BC").build(kp.getPrivate());
        return b.build(signer);
    }
    public static void main(String[] args) throws Exception {
        Security.addProvider(new BouncyCastleProvider());
        Provider bc = Security.getProvider("BC");
        require(bc.getVersionStr().startsWith("1.87"), "provider version " + bc.getVersionStr());
        KeyPairGenerator gen = KeyPairGenerator.getInstance("RSA", "BC");
        gen.initialize(2048);
        KeyPair kp = gen.generateKeyPair();
        for (boolean nested : new boolean[] {false, true}) {
            String marker = nested ? "SYNTHETIC-NESTED-OTHERNAME" : "SYNTHETIC-OTHERNAME";
            X509CertificateHolder h = certificate(kp, nested, marker);
            X509Certificate cert = new JcaX509CertificateConverter().setProvider("BC").getCertificate(h);
            cert.verify(kp.getPublic(), "BC");
            parser(cert.getEncoded(), "application/pkix-cert", marker);
            StringWriter writer = new StringWriter();
            try (JcaPEMWriter pem = new JcaPEMWriter(writer)) { pem.writeObject(cert); }
            parser(writer.toString().getBytes(StandardCharsets.US_ASCII), "application/x-pem-file", marker);
            byte[] pkcs = CertificateFactory.getInstance("X.509").generateCertPath(List.of(cert)).getEncoded("PKCS7");
            parser(pkcs, "application/pkcs7-signature", marker);
            byte[] content = "synthetic CMS content".getBytes(StandardCharsets.UTF_8);
            CMSSignedDataGenerator cms = new CMSSignedDataGenerator();
            cms.addSignerInfoGenerator(new JcaSignerInfoGeneratorBuilder(new JcaDigestCalculatorProviderBuilder()
                    .setProvider("BC").build()).build(new JcaContentSignerBuilder("SHA256withRSA")
                    .setProvider("BC").build(kp.getPrivate()), h));
            cms.addCertificate(h);
            CMSSignedData signed = cms.generate(new CMSProcessableByteArray(content), true);
            CMSSignedData parsed = new CMSSignedData(signed.getEncoded());
            require(parsed.getSignerInfos().getSigners().iterator().next().verify(
                    new JcaSimpleSignerInfoVerifierBuilder().setProvider("BC").build(h)), "CMS signature");
            require(Arrays.equals((byte[]) parsed.getSignedContent().getContent(), content), "CMS content");
        }
        byte[] key = "synthetic-test-key".getBytes(StandardCharsets.UTF_8);
        byte[] msg = "synthetic HMAC marker".getBytes(StandardCharsets.UTF_8);
        HMac nativeMac = new HMac(new SHA256Digest());
        nativeMac.init(new KeyParameter(key));
        nativeMac.update(msg, 0, msg.length);
        byte[] actual = new byte[nativeMac.getMacSize()];
        nativeMac.doFinal(actual, 0);
        Mac jca = Mac.getInstance("HmacSHA256");
        jca.init(new SecretKeySpec(key, "HmacSHA256"));
        require(Arrays.equals(actual, jca.doFinal(msg)), "HMAC");
        EthereumAddressValidatorService ethereum = new EthereumAddressValidatorService();
        require(ethereum.validateEthereumAddress("0x52908400098527886E0F7030069857D2E4169EE7"), "EIP55 public test vector");
        require(!ethereum.validateEthereumAddress("0x52908400098527886e0F7030069857D2E4169EE7"), "EIP55 invalid case");
        System.out.println("BC_CMS_HMAC_EIP55_PASS");
    }
}
