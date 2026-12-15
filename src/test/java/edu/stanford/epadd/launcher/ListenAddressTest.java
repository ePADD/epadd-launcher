package edu.stanford.epadd.launcher;

import org.junit.Rule;
import org.junit.Test;
import org.junit.rules.TemporaryFolder;

import java.io.File;
import java.io.FileOutputStream;
import java.io.StringReader;
import java.util.Properties;
import java.util.zip.ZipEntry;
import java.util.zip.ZipOutputStream;

import static org.junit.Assert.*;

public class ListenAddressTest {

    @Rule
    public TemporaryFolder tmp = new TemporaryFolder();

    @Test
    public void archivistModesListenOnlyOnThisComputer() {
        assertEquals("127.0.0.1", ePADD.listenAddress(null, false));
        assertEquals("127.0.0.1", ePADD.listenAddress("  ", false));
    }

    @Test
    public void visitorModesListenOnAllInterfaces() {
        assertNull(ePADD.listenAddress(null, true));
    }

    @Test
    public void epaddHostOverrides() {
        assertEquals("0.0.0.0", ePADD.listenAddress(" 0.0.0.0 ", false));
        assertEquals("127.0.0.1", ePADD.listenAddress("127.0.0.1", true));
    }

    @Test
    public void startupModeFollowsTheWebapp() {
        assertEquals("appraisal", ePADD.startupMode(null));
        assertEquals("delivery", ePADD.startupMode("Delivery"));
        System.setProperty("epadd.mode.processing", "1");
        try {
            assertEquals("processing", ePADD.startupMode("delivery"));
        } finally {
            System.clearProperty("epadd.mode.processing");
        }
    }

    @Test
    public void discoveryEditionIsRecognisedByItsMarker() throws Exception {
        assertTrue(ePADD.isDiscoveryEdition(war("discovery.war", ePADD.DISCOVERY_EDITION_MARKER)));
        assertFalse(ePADD.isDiscoveryEdition(war("full.war", "WEB-INF/web.xml")));
        assertFalse(ePADD.isDiscoveryEdition(new File(tmp.getRoot(), "missing.war")));
    }

    @Test
    public void windowsBaseDirDoesNotHideOtherSettings() throws Exception {
        for (String dir : new String[]{"C:\\", "C:\\users\\smith"}) {
            Properties props = ePADD.readProperties(new StringReader("epadd.mode=delivery\r\n#epadd.host=127.0.0.1\r\n"
                    + "epadd.base.dir=" + dir + "\r\nepadd.host=0.0.0.0\r\n"));
            assertEquals("delivery", props.getProperty("epadd.mode"));
            assertEquals("0.0.0.0", props.getProperty("epadd.host"));
        }
    }

    private File war(String name, String entry) throws Exception {
        File f = new File(tmp.getRoot(), name);
        try (ZipOutputStream zip = new ZipOutputStream(new FileOutputStream(f))) {
            zip.putNextEntry(new ZipEntry(entry));
            zip.closeEntry();
        }
        return f;
    }
}
