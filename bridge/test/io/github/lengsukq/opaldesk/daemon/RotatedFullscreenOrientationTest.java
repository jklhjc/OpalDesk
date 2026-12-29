package io.github.lengsukq.opaldesk.daemon;

import io.github.lengsukq.opaldesk.daemon.compositor.CompositorEngine;
import io.github.lengsukq.opaldesk.daemon.compositor.VirtualDisplayPool;
import io.github.lengsukq.opaldesk.daemon.compositor.WindowSession;
import io.github.lengsukq.opaldesk.daemon.config.DaemonConfig;
import io.github.lengsukq.opaldesk.daemon.geometry.DisplayGeometryUtil;
import io.github.lengsukq.opaldesk.daemon.ipc.BridgeProtocol;
import org.junit.Rule;
import org.junit.Test;
import org.junit.rules.TemporaryFolder;

import static org.junit.Assert.*;

/**
 * "Rotate app only": with the desktop portrait lock on, a fullscreen landscape request must not turn
 * the portrait canvas. The daemon instead hands out a transposed buffer (height x width) and flags the
 * window with {@code rotatedFullscreen} so the helper turns just that app layer.
 */
public class RotatedFullscreenOrientationTest {
    private static final String APP = "com.example.video";
    private static final String PLAYER = APP + "/.Player";
    private static final int PORTRAIT = 1;
    private static final int SENSOR_LANDSCAPE = 6;
    private static final int CANVAS_W = 1080;
    private static final int CANVAS_H = 2400;

    @Rule public TemporaryFolder tmp = new TemporaryFolder();
    private final CompositorEngineTest.RecordingDriver driver = new CompositorEngineTest.RecordingDriver();
    private final CompositorEngineTest.FakeRuntime runtime = new CompositorEngineTest.FakeRuntime();
    private DaemonConfig config;
    private CompositorEngine engine;
    private WindowSession player;

    private void start() throws Exception {
        config = new DaemonConfig(tmp.newFile());
        config.updateRuntimeConfig(BridgeProtocol.INPUT_BACKEND_AUTO, 4, CANVAS_W, CANVAS_H, 240, 64, 28, 0, 0, 240, true);
        config.updateDisplayPrefs(-1, -1, DisplayGeometryUtil.WINDOW_SUPERSAMPLE_NATIVE_1X);
        engine = new CompositorEngine(config, new VirtualDisplayPool(driver, 4, false), runtime, null);
        int id = engine.openOrFocusWindow(APP, "", 0, 0, 0, 0);
        assertTrue(engine.updateWindowFrame(id, 100, 400, 800, 1100, BridgeProtocol.PRES_FLOATING));
        assertTrue(engine.attachWindowSurface(id, new Object(), 0, 0, 0, 60f) > 0);
        engine.reconcileWithSystemTasks();
        player = engine.getWindowSnapshot(id);
    }

    private void request(int direction) {
        assertTrue(engine.onAppOrientationRequested(player.taskId, player.displayId, PLAYER, direction, true));
    }

    private void fullscreen() {
        assertTrue(engine.performWindowAction(player.windowId, BridgeProtocol.WIN_ACTION_TOGGLE_FULLSCREEN, null));
    }

    @Test public void enabledTurnsOnlyTheAppLayer() throws Exception {
        start();
        config.setRotateFullscreenApp(true);
        fullscreen();
        request(SENSOR_LANDSCAPE);
        assertEquals(CANVAS_H, player.contentWidth);
        assertEquals(CANVAS_W, player.contentHeight);
        assertTrue(player.rotatedFullscreen);
        assertTrue(player.frame.width() < player.frame.height());
        assertTrue(player.toJson().contains("\"rotatedFullscreen\":true"));
    }

    @Test public void leavingTheAppRestoresThePortraitCanvas() throws Exception {
        start();
        config.setRotateFullscreenApp(true);
        fullscreen();
        request(SENSOR_LANDSCAPE);
        assertTrue(player.rotatedFullscreen);
        request(PORTRAIT);
        assertFalse(player.rotatedFullscreen);
        assertTrue(player.contentHeight > player.contentWidth);
        assertFalse(player.toJson().contains("rotatedFullscreen"));
        assertTrue(player.frame.width() < player.frame.height());
    }

    @Test public void disabledKeepsTheSixteenByNineFit() throws Exception {
        start();
        config.setRotateFullscreenApp(false);
        fullscreen();
        request(SENSOR_LANDSCAPE);
        assertFalse(player.rotatedFullscreen);
        assertEquals(16f / 9f, player.contentWidth / (float) player.contentHeight, 0.02f);
        assertTrue(player.contentWidth <= CANVAS_W);
    }
}
