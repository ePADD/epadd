package edu.stanford.muse.LabelManager;

import org.junit.Rule;
import org.junit.Test;
import org.junit.rules.TemporaryFolder;

import java.io.File;
import java.io.IOException;
import java.util.Collections;
import java.util.Set;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.fail;

/** Issue #525: a failed label write must report the real cause instead of a NullPointerException. */
public class LabelManagerTest {

    @Rule
    public TemporaryFolder tmp = new TemporaryFolder();

    @Test
    public void writeToMissingDirectoryThrowsIOExceptionWithPath() {
        LabelManager lm = new LabelManager("test");
        File missing = new File(tmp.getRoot(), "does-not-exist");
        try {
            lm.writeObjectToStream(missing.getPath(), Collections.emptyMap());
            fail("expected an IOException");
        } catch (IOException e) {
            assertTrue(e.getMessage(), e.getMessage().contains(missing.getPath()));
            assertTrue(e.getCause() instanceof IOException);
        }
    }

    @Test
    public void writeAndReadBackRoundTrips() throws IOException {
        LabelManager lm = new LabelManager("test");
        lm.setLabels("doc-1", Set.of(LabelManager.LABELID_DNT, LabelManager.LABELID_CFR));
        lm.setLabels("doc-2", Set.of(LabelManager.LABELID_DNT));

        File dir = tmp.newFolder("labels");
        lm.writeObjectToStream(dir.getPath(), Collections.emptyMap());

        LabelManager read = LabelManager.readObjectFromStream("test", dir.getPath());
        assertEquals(Set.of(LabelManager.LABELID_DNT, LabelManager.LABELID_CFR), read.getLabelIDs("doc-1"));
        assertEquals(Set.of(LabelManager.LABELID_DNT), read.getLabelIDs("doc-2"));
        assertEquals(lm.getAllLabels().size(), read.getAllLabels().size());
    }
}
