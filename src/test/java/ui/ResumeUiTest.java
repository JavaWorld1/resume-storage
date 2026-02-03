package ui;

import org.junit.jupiter.api.Test;
import ui.page.ResumePage;

import static org.junit.jupiter.api.Assertions.assertTrue;

class ResumeUiTest extends BaseUiTest {

    @Test
    void userCanCreateResume() {

        ResumePage page = new ResumePage(driver);

        page.open();

        String email =
                "ui_" + System.currentTimeMillis() + "@mail.ru";

        page.createResume(
                "UI User",
                email,
                3
        );

        assertTrue(
                page.getMessage().contains("Резюме создано")
        );
    }
}
