package fr.formation.selenium.pages;

import org.openqa.selenium.WebDriver;

/** Page accessible uniquement connecté·e : elle possède l'en-tête de navigation. */
public abstract class PageConnectee extends BasePage {

    private final Header header;

    protected PageConnectee(WebDriver driver) {
        super(driver);
        this.header = new Header(driver);
    }

    public Header header() {
        return header;
    }
}
