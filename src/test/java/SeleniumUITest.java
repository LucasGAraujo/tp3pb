import io.javalin.Javalin;
import org.junit.jupiter.api.*;
import org.openqa.selenium.*;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.example.Main;

import java.time.Duration;

@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
public class SeleniumUITest {

    private static Javalin app;
    private WebDriver driver;

    @BeforeAll
    static void startServer() {
        app = Main.startApp(7079);
    }

    @BeforeEach
    void setup() {
        driver = new ChromeDriver();
        driver.get("http://localhost:7079/");
    }

    @Test
    @Order(1)
    void deveCriarENavegarEntreTelas() {
        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(5));

        wait.until(ExpectedConditions.elementToBeClickable(By.linkText("Novo Produto"))).click();
        driver.findElement(By.name("nome")).sendKeys("Cabo HDMI");
        driver.findElement(By.name("preco")).sendKeys("59.99");
        driver.findElement(By.name("estoque")).sendKeys("15");
        driver.findElement(By.cssSelector("button[type='submit']")).click();

        WebElement table = wait.until(ExpectedConditions.presenceOfElementLocated(By.tagName("table")));
        Assertions.assertTrue(table.getText().contains("Cabo HDMI"));
    }

    @Test
    @Order(2)
    void deveEditarProduto() {
        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(5));

        wait.until(ExpectedConditions.elementToBeClickable(By.linkText("Editar"))).click();
        WebElement nomeInput = driver.findElement(By.name("nome"));
        nomeInput.clear();
        nomeInput.sendKeys("Cabo HDMI Premium");
        driver.findElement(By.cssSelector("button[type='submit']")).click();

        WebElement table = wait.until(ExpectedConditions.presenceOfElementLocated(By.tagName("table")));
        Assertions.assertTrue(table.getText().contains("Cabo HDMI Premium"));
    }


    @Test
    @Order(3)
    void deveExcluirProduto() {
        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(5));

        WebElement table = wait.until(ExpectedConditions.presenceOfElementLocated(By.tagName("table")));

        WebElement firstRow = table.findElement(By.cssSelector("tbody tr:first-child"));
        String nomeProduto = firstRow.findElement(By.cssSelector("td:nth-child(2)")).getText();

        WebElement excluirBtn = firstRow.findElement(By.cssSelector("form button[type='submit']"));
        excluirBtn.click();

        try {
            Alert alert = wait.until(ExpectedConditions.alertIsPresent());
            alert.accept();
        } catch (TimeoutException e) {
        }

        wait.until(ExpectedConditions.invisibilityOfElementWithText(By.cssSelector("table tbody tr td:nth-child(2)"), nomeProduto));

        table = driver.findElement(By.tagName("table"));
        Assertions.assertFalse(table.getText().contains(nomeProduto));
    }

    @Test
    @Order(4)
    void naoDevePermitirCamposVazios() {
        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(5));

        wait.until(ExpectedConditions.elementToBeClickable(By.linkText("Novo Produto"))).click();
        driver.findElement(By.cssSelector("button[type='submit']")).click();

        Assertions.assertTrue(driver.getPageSource().contains("Preencha todos os campos")
                || driver.getCurrentUrl().contains("/novo"));
    }

    @AfterEach
    void teardown() {
        if (driver != null) driver.quit();
    }

    @AfterAll
    static void stopServer() {
        if (app != null) app.stop();
    }
}
