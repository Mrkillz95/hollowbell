package net.jj.hollowbell.client.render;

import java.lang.management.ManagementFactory;

/**
 * Counters for measuring how much drawing him costs (draw calls, render-thread time, memory made per frame, glass
 * sorts). Off unless the dev autotest turns it on; when off each counter is a single false check.
 */
public final class RenderStats {
    private RenderStats() {}

    /** set only by the dev autotest */
    public static volatile boolean on;

    public static long frames, renderNs, glassNs, draws, glassDraws, sortsStarted, sortUploads, allocBytes;
    /** the first time his meshes went to the GPU: how long the frame spent on it, and how many frames it took */
    public static long uploadNs, uploadMaxFrameNs;

    public static int uploadFrames;

    /** set once reading memory made has failed (a trimmed Java without jdk.management): counted as none from then */
    private static boolean noAllocCount;

    /**
     * memory this thread has made so far (0 where this Java can't tell). The com.sun class it needs is loaded the
     * first time this is asked, not with this class (which drawing him uses), and a Java without it never crashes
     */
    public static long allocated() {
        if (noAllocCount) return 0;
        try {
            com.sun.management.ThreadMXBean mx = Alloc.MX;
            if (mx != null) return mx.getCurrentThreadAllocatedBytes();
        } catch (LinkageError | RuntimeException ex) {
            // (falls through)
        }
        noAllocCount = true;
        return 0;
    }

    private static final class Alloc {
        static final com.sun.management.ThreadMXBean MX =
                ManagementFactory.getThreadMXBean() instanceof com.sun.management.ThreadMXBean t ? t : null;
    }

    public static void reset() {
        frames = renderNs = glassNs = draws = glassDraws = sortsStarted = sortUploads = allocBytes = 0;
    }
}
