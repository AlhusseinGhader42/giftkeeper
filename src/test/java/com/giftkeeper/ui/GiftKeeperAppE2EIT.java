package com.giftkeeper.ui;

import org.assertj.swing.edt.FailOnThreadViolationRepaintManager;
import org.assertj.swing.edt.GuiActionRunner;
import org.assertj.swing.fixture.FrameFixture;
import org.assertj.swing.junit.testcase.AssertJSwingJUnitTestCase;
import org.junit.BeforeClass;
import org.junit.Test;

import static org.assertj.core.api.Assertions.assertThat;

public class GiftKeeperAppE2EIT extends AssertJSwingJUnitTestCase {

    private FrameFixture window;

    @BeforeClass
    public static void installEDTViolationCheck() {
        FailOnThreadViolationRepaintManager.install();
    }

    @Override
    protected void onSetUp() {
        GiftKeeperApp app = GuiActionRunner.execute(GiftKeeperApp::new);
        window = new FrameFixture(robot(), app.frame());
        window.show(); // shows the frame
    }

    @Test
    public void e2e_loadDemo_shouldPopulateList_thenClearShouldEmptyList() {
        window.button("loadDemoButton").click();

        String[] items = window.list("giftList").contents();
        assertThat(items).containsExactly("Chocolate", "Book");

        window.button("clearButton").click();
        assertThat(window.list("giftList").contents()).isEmpty();
    }

    @Override
    protected void onTearDown() {
        if (window != null) {
            window.cleanUp();
        }
    }
}
