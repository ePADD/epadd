package edu.stanford.epadd.util;

import edu.stanford.muse.webapp.ModeConfig;
import edu.stanford.muse.webapp.ModeConfig.Mode;
import org.junit.Test;

import javax.servlet.FilterChain;
import javax.servlet.ServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.lang.reflect.Proxy;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicInteger;

import static org.junit.Assert.*;

public class ArchivistModeFilterTest {

    /** Runs the filter in the given mode and returns the error it sent, or 0 if it passed the request on. */
    private static int run(Mode mode) throws Exception {
        ServletRequest request = (ServletRequest) Proxy.newProxyInstance(
                ArchivistModeFilterTest.class.getClassLoader(), new Class<?>[]{ServletRequest.class},
                (proxy, m, args) -> {
                    throw new UnsupportedOperationException(m.getName());
                });

        AtomicInteger error = new AtomicInteger();
        HttpServletResponse response = (HttpServletResponse) Proxy.newProxyInstance(
                ArchivistModeFilterTest.class.getClassLoader(), new Class<?>[]{HttpServletResponse.class},
                (proxy, m, args) -> {
                    if (m.getName().equals("sendError")) {
                        error.set((Integer) args[0]);
                        return null;
                    }
                    throw new UnsupportedOperationException(m.getName());
                });

        AtomicBoolean passed = new AtomicBoolean();
        FilterChain chain = (req, resp) -> passed.set(true);

        Mode old = ModeConfig.mode;
        ModeConfig.mode = mode;
        try {
            new ArchivistModeFilter().doFilter(request, response, chain);
        } finally {
            ModeConfig.mode = old;
        }
        assertNotEquals("the request must either be passed on or refused", passed.get(), error.get() != 0);
        return error.get();
    }

    @Test
    public void archivistModesArePassedOn() throws Exception {
        assertEquals(0, run(Mode.APPRAISAL));
        assertEquals(0, run(Mode.PROCESSING));
    }

    @Test
    public void otherModesAreRefused() throws Exception {
        assertEquals(HttpServletResponse.SC_FORBIDDEN, run(Mode.DISCOVERY));
        assertEquals(HttpServletResponse.SC_FORBIDDEN, run(Mode.DELIVERY));
        assertEquals(HttpServletResponse.SC_FORBIDDEN, run(Mode.SERVER_MODE));
    }
}
