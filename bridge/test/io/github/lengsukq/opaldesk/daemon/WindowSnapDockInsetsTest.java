package io.github.lengsukq.opaldesk.daemon;

import io.github.lengsukq.opaldesk.daemon.geometry.DisplayGeometryUtil;
import io.github.lengsukq.opaldesk.daemon.geometry.WindowSnapGeometry;
import io.github.lengsukq.opaldesk.daemon.ipc.BridgeProtocol;
import org.junit.Test;
import static org.junit.Assert.*;

public class WindowSnapDockInsetsTest {
    @Test public void snapsAndMaximizeRespectSideDock() {
        DisplayGeometryUtil.IntRect left = WindowSnapGeometry.computeSnapFrame(
                BridgeProtocol.PRES_SNAP_LEFT, 1920, 1200, 320, 0, 0, 80, 0);
        DisplayGeometryUtil.IntRect right = WindowSnapGeometry.computeSnapFrame(
                BridgeProtocol.PRES_SNAP_RIGHT, 1920, 1200, 320, 0, 0, 80, 0);
        assertEquals(160, left.left);
        assertTrue(left.right < right.left);
        DisplayGeometryUtil.IntRect max = WindowSnapGeometry.computeSnapFrame(
                BridgeProtocol.PRES_MAXIMIZED, 1920, 1200, 320, 0, 0, 0, 80);
        assertEquals(1760, max.right);
        DisplayGeometryUtil.IntRect edgeToEdge = WindowSnapGeometry.computeSnapFrame(
                BridgeProtocol.PRES_MAXIMIZED, 1920, 1200, 320, 0, 0, 0, 0);
        assertEquals(0, edgeToEdge.left);
        assertEquals(0, edgeToEdge.top);
        assertEquals(1920, edgeToEdge.right);
        assertEquals(1200, edgeToEdge.bottom);
        DisplayGeometryUtil.IntRect parkedDock = WindowSnapGeometry.computeSnapFrame(
                BridgeProtocol.PRES_MAXIMIZED, 1920, 1200, 320, 70, 0, 0, 0);
        assertEquals(0, parkedDock.top);
        assertEquals(1200 - 140, parkedDock.bottom);
        assertEquals(0, parkedDock.left);
        assertEquals(1920, parkedDock.right);
        DisplayGeometryUtil.IntRect full = WindowSnapGeometry.computeSnapFrame(
                BridgeProtocol.PRES_FULLSCREEN, 1920, 1200, 320, 0, 0, 80, 0);
        assertEquals(0, full.left);
        assertEquals(1920, full.right);
    }
}
