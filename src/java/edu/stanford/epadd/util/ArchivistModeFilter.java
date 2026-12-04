package edu.stanford.epadd.util;

import java.io.IOException;
import javax.servlet.Filter;
import javax.servlet.FilterChain;
import javax.servlet.FilterConfig;
import javax.servlet.ServletException;
import javax.servlet.ServletRequest;
import javax.servlet.ServletResponse;
import javax.servlet.annotation.WebFilter;
import javax.servlet.http.HttpServletResponse;
import edu.stanford.muse.webapp.ModeConfig;

/**
 * Refuses the endpoints that delete, create or read files on the server unless ePADD runs in Appraisal or Processing
 * mode. Only the archivist uses these modes, while Discovery and Delivery are used by researchers and visitors, who
 * must not be able to delete collections or look at the server's folders. ePADD has no login, so hiding the buttons
 * in those modes is not enough.
 */
@WebFilter(filterName = "ArchivistModeFilter", urlPatterns = {"/ajax/delFolder", "/ajax/newFolder", "/ajax/sidecarFileDelete", "/ajax/emailConvert"})
public class ArchivistModeFilter implements Filter {

    @Override
    public void init(FilterConfig filterConfig) {
    }

    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain) throws IOException, ServletException {
        if (isAllowed(ModeConfig.mode))
            chain.doFilter(request, response);
        else
            ((HttpServletResponse) response).sendError(HttpServletResponse.SC_FORBIDDEN);
    }

    @Override
    public void destroy() {
    }

    static boolean isAllowed(ModeConfig.Mode mode) {
        return mode == ModeConfig.Mode.APPRAISAL || mode == ModeConfig.Mode.PROCESSING;
    }
}
