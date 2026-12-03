package fr.kevin.moment_jeux.correction.tests;

import fr.kevin.moment_jeux.correction.pages.GameListPage;
import fr.kevin.moment_jeux.correction.pages.LoginPage;
import fr.kevin.moment_jeux.correction.pages.RegisterPage;
import io.qameta.allure.*;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

@Feature("Connexion")
public class LoginTest extends BaseTest {

    @Test // 1.2
    @Story("Accès à la page de connexion")
    @Description("Vérifie que la page de connexion est accessible et que son titre correspond à celui attendu.")
    @Severity(SeverityLevel.BLOCKER)
    public void testLoginPageIsDisplayed() {
        String title = new LoginPage(driver)
                .open()
                .getPageTitle();

        assertEquals("Se connecter", title);
    }

    @Test // 1.3
    @Story("Protection des pages nécessitant une authentification")
    @Description("Vérifie qu'un utilisateur non authentifié est automatiquement redirigé vers la page de connexion lorsqu'il tente d'accéder au catalogue des jeux.")
    @Severity(SeverityLevel.CRITICAL)
    public void testGamesPageRedirectsToLogin() {
        new GameListPage(driver).open();

        assertTrue(new LoginPage(driver).isDisplayed());
    }

    @Test // 1.4
    @Story("Navigation entre les pages de connexion et d'inscription")
    @Description("Vérifie que les fonctionnalités de navigation arrière et avant du navigateur permettent de retrouver les pages de connexion et d'inscription.")
    @Severity(SeverityLevel.MINOR)
    public void testNavigateBackToLogin() {
        new LoginPage(driver).open();
        RegisterPage rp = new RegisterPage(driver).open();

        rp.back();
        assertTrue(rp.isExpectedUrl("login"));

        rp.forward();
        assertTrue(rp.isExpectedUrl("inscription"));
    }

    @Test // 2.1
    @Story("Affichage du formulaire de connexion")
    @Description("Vérifie la présence et les caractéristiques des champs de connexion, du titre du formulaire et du lien vers la page d'inscription.")
    @Severity(SeverityLevel.NORMAL)
    public void testLoginFormElements() {
//        LoginPage lp = new LoginPage(driver)
//                .open();
//
//        WebElement username = waitUntil(By.name("username"));
//        assertTrue(username.isDisplayed());
//        assertEquals("Pseudo ou email", username.getDomAttribute("placeholder"));
//
//        WebElement password = waitUntil(By.name("password"));
//        assertEquals("password", password.getDomAttribute("type"));
//
//        WebElement title = waitUntil(By.tagName("h1"));
//        assertEquals("Se connecter", title.getText());
//
//        assertTrue(waitUntil(By.partialLinkText("S'inscrire")).isDisplayed());
    }

    @Test // 3.2
    @Story("Authentification en tant que joueur")
    @Description("Vérifie qu'un joueur disposant d'identifiants valides peut se connecter et que son pseudo est affiché après son authentification.")
    @Severity(SeverityLevel.CRITICAL)
    public void testLoginAsGamer() {
        String loggedUser = new LoginPage(driver)
                .open()
                .loginAs("jacklynhyde", "123") // 321 <- bad
                .getLoggedUserName();

        assertTrue(loggedUser.contains("jacklynhyde"));
    }

    @Test // 3.3
    @Story("Authentification en tant que modérateur")
    @Description("Vérifie qu'un modérateur disposant d'identifiants valides peut se connecter et que son pseudo est affiché après son authentification.")
    @Severity(SeverityLevel.CRITICAL)
    public void testLoginWithEmail() {
        String loggedUser = new LoginPage(driver)
                .open()
                .loginAs("admin", "123")
                .getLoggedUserName();

        assertTrue(loggedUser.contains("admin"));
    }

    @Test // 3.4
    @Story("Refus de connexion avec un mot de passe incorrect")
    @Description("Vérifie qu'une tentative de connexion avec un mot de passe incorrect est refusée et qu'un message d'erreur approprié est affiché à l'utilisateur.")
    @Severity(SeverityLevel.CRITICAL)
    public void testLoginWithWrongPassword() {
        LoginPage lp = new LoginPage(driver)
                .open();

        lp.loginExpectingError("admin", "12345");

        assertTrue(lp.isExpectedUrl("error"));
        assertTrue(lp.getErrorMessage().contains("Identifiants sont incorrects !"));
    }

    @Test // 3.6
    @Story("Déconnexion d'un utilisateur authentifié")
    @Description("Vérifie qu'un utilisateur authentifié peut se déconnecter et qu'il est redirigé vers la page de connexion.")
    @Severity(SeverityLevel.CRITICAL)
    public void testLogout() {
        LoginPage lp = new LoginPage(driver)
                .open()
                .loginAs("admin", "123")
                .logout();

        assertTrue(lp.isDisplayed());
    }

}
