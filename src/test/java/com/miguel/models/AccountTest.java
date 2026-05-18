package com.miguel.models;

import static org.junit.jupiter.api.Assertions.*;
import static org.junit.jupiter.api.Assumptions.assumeTrue;
import static org.junit.jupiter.api.Assumptions.assumingThat;

import java.math.BigDecimal;
import java.time.Duration;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.Properties;
import java.util.concurrent.TimeUnit;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.condition.DisabledIfEnvironmentVariable;
import org.junit.jupiter.api.condition.DisabledIfSystemProperty;
import org.junit.jupiter.api.condition.DisabledOnJre;
import org.junit.jupiter.api.condition.DisabledOnOs;
import org.junit.jupiter.api.condition.EnabledIfEnvironmentVariable;
import org.junit.jupiter.api.condition.EnabledIfSystemProperty;
import org.junit.jupiter.api.condition.EnabledOnJre;
import org.junit.jupiter.api.condition.EnabledOnOs;
import org.junit.jupiter.api.condition.JRE;
import org.junit.jupiter.api.condition.OS;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvFileSource;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.ValueSource;

import com.miguel.exceptions.InsufficientMoney;

public class AccountTest {

  Account account;

  private TestInfo testInfo;
  private TestReporter testReporter;

  @BeforeEach
  void initMetodoTest(TestInfo testInfo, TestReporter testReporter) {
    this.account = new Account("Miguel", new BigDecimal("1000.12345"));
    this.testInfo = testInfo;
    this.testReporter = testReporter;
    testReporter.publishEntry("Iniciando Metodo.");
    testReporter.publishEntry(
        " ejecutando: " + testInfo.getDisplayName() + " " + testInfo.getTestMethod().orElse(null).getName()
            + " con las etiquetas " + testInfo.getTags());
  }

  @AfterEach
  void tearDown() {
    this.testReporter.publishEntry("Finalizando el metodo de prueba.");
  }

  @BeforeAll
  static void beforeAll() {
    System.out.println("inicializando el test");
  }

  @AfterAll
  static void afterAll() {
    System.out.println("finalizando el test");
  }

  @Tag("cuenta")
  @Nested
  @DisplayName("Probando atributos de la cuenta corriente")
  class CuentaTestNombreSaldo {
    @Test
    @DisplayName("Nombre Cuenta")
    void testNombreCuenta() {

      testReporter.publishEntry(testInfo.getTags().toString());
      if (testInfo.getTags().contains("cuenta")) {
        testReporter.publishEntry("hacer algo con la etiqueta cuenta");
      }
      // cuenta.setPersona("Andres");
      String esperado = "Miguel";
      String real = account.getPerson();
      assertNotNull(real, () -> "La cuenta no puede ser nula");
      assertEquals(esperado, real, () -> "El nombre de la cuenta no es el que se esperaba: se esperaba " + esperado
          + " sin embargo fue " + real);
      assertTrue(real.equals("Andres"), () -> "nombre cuenta esperada debe ser igual a la real");
    }

    @Test
    @DisplayName("El saldo, que no sea null, mayor que cero, valor esperado.")
    void testSaldoCuenta() {
      assertNotNull(account.getBalance());
      assertEquals(1000.12345, account.getBalance().doubleValue());
      assertFalse(account.getBalance().compareTo(BigDecimal.ZERO) < 0);
      assertTrue(account.getBalance().compareTo(BigDecimal.ZERO) > 0);
    }

    @Test
    @DisplayName("Testeando referencias que sean iguales con el método equals.")
    void testReferenciaCuenta() {
      Account cuenta2 = new Account("John Doe", new BigDecimal("8900.9997"));

      assertNotEquals(cuenta2, account, () -> "Las Cuentas son iguales");
      // assertEquals(cuenta2, account, () -> "Las Cuentas no son iguales");
    }

  }

  @Nested
  class CuentaOperacionesTest {
    @Tag("cuenta")
    @Test
    void testDebitoCuenta() {
      account.debit(new BigDecimal(100));
      assertNotNull(account.getBalance());
      assertEquals(900, account.getBalance().intValue());
      assertEquals("900.12345", account.getBalance().toPlainString());
    }

    @Tag("cuenta")
    @Test
    void testCreditoCuenta() {
      account.credit(new BigDecimal(100));
      assertNotNull(account.getBalance());
      assertEquals(1100, account.getBalance().intValue());
      assertEquals("1100.12345", account.getBalance().toPlainString());
    }

    @Tag("cuenta")
    @Tag("banco")
    @Test
    void testTransferirDineroCuentas() {
      Account account = new Account("Jhon Doe", new BigDecimal("2500"));
      Account account2 = new Account("Andres", new BigDecimal("1500.8989"));

      Bank bank = new Bank();
      bank.setName("BBVA");
      bank.transfer(account2, account2, new BigDecimal(500));
      assertEquals("1000.8989", account2.getBalance().toPlainString());
      assertEquals("3000", account.getBalance().toPlainString());
    }
  }

  @Test
  @Tag("cuenta")
  @Tag("error")
  void testDineroInsuficienteExceptionCuenta() {
    Exception exception = assertThrows(InsufficientMoney.class, () -> {
      account.debit(new BigDecimal(1500));
    });
    String actual = exception.getMessage();
    String esperado = "Dinero Insuficiente";
    assertEquals(esperado, actual);
  }

  @Test
  @Tag("cuenta")
  @Tag("banco")
  // @Disabled
  @DisplayName("probando relaciones entre las cuentas y el banco con assertAll.")
  void testRelacionBancoCuentas() {
    // fail();
    Account cuenta1 = new Account("Jhon Doe", new BigDecimal("2500"));
    Account cuenta2 = new Account("Andres", new BigDecimal("1500.8989"));

    Bank banco = new Bank();
    banco.addAccount(cuenta1);
    banco.addAccount(cuenta2);

    banco.setName("Banco del Estado");
    banco.transfer(cuenta2, cuenta1, new BigDecimal(500));
    assertAll(() -> assertEquals("1000.8989", cuenta2.getBalance().toPlainString(),
        () -> "el valor del saldo de la cuenta2 no es el esperado."),
        () -> assertEquals("3000", cuenta1.getBalance().toPlainString(),
            () -> "el valor del saldo de la cuenta1 no es el esperado."),
        () -> assertEquals(2, banco.getAccounts().size(), () -> "el banco no tienes las cuentas esperadas"),
        () -> assertEquals("Banco del Estado", cuenta1.getBank().getName()),
        () -> assertEquals("Andres", banco.getAccounts().stream()
            .filter(c -> c.getPerson().equals("Andres"))
            .findFirst()
            .get().getPerson()),
        () -> assertTrue(banco.getAccounts().stream()
            .anyMatch(c -> c.getPerson().equals("Jhon Doe"))));
  }

  @Nested
  class SistemaOperativoTest {
    @Test
    @EnabledOnOs(OS.WINDOWS)
    void testSoloWindows() {
    }

    @Test
    @EnabledOnOs({ OS.LINUX, OS.MAC })
    void testSoloLinuxMac() {
    }

    @Test
    @DisabledOnOs(OS.WINDOWS)
    void testNoWindows() {
    }
  }

  @Nested
  class JavaVersionTest {
    @Test
    @EnabledOnJre(JRE.JAVA_8)
    void soloJdk8() {
    }

    @Test
    @EnabledOnJre(JRE.JAVA_15)
    void soloJDK15() {
    }

    @Test
    @DisabledOnJre(JRE.JAVA_15)
    void testNoJDK15() {
    }
  }

  @Nested
  class SistemPropertiesTest {
    @Test
    void imprimirSystemProperties() {
      Properties properties = System.getProperties();
      properties.forEach((k, v) -> System.out.println(k + ":" + v));
    }

    @Test
    @EnabledIfSystemProperty(named = "java.version", matches = ".*15.*")
    void testJavaVersion() {
    }

    @Test
    @DisabledIfSystemProperty(named = "os.arch", matches = ".*32.*")
    void testSolo64() {
    }

    @Test
    @EnabledIfSystemProperty(named = "os.arch", matches = ".*32.*")
    void testNO64() {
    }

    @Test
    @EnabledIfSystemProperty(named = "user.name", matches = "aguzm")
    void testUsername() {
    }

    @Test
    @EnabledIfSystemProperty(named = "ENV", matches = "dev")
    void testDev() {
    }
  }

  @Nested
  class VariableAmbienteTest {
    @Test
    void imprimirVariablesAmbiente() {
      Map<String, String> getenv = System.getenv();
      getenv.forEach((k, v) -> System.out.println(k + " = " + v));
    }

    @Test
    @EnabledIfEnvironmentVariable(named = "JAVA_HOME", matches = ".*jdk-15.0.1.*")
    void testJavaHome() {
    }

    @Test
    @EnabledIfEnvironmentVariable(named = "NUMBER_OF_PROCESSORS", matches = "8")
    void testProcesadores() {
    }

    @Test
    @EnabledIfEnvironmentVariable(named = "ENVIRONMENT", matches = "dev")
    void testEnv() {
    }

    @Test
    @DisabledIfEnvironmentVariable(named = "ENVIRONMENT", matches = "prod")
    void testEnvProdDisabled() {
    }

  }

  @Test
  @DisplayName("Test Saldo Cuenta Dev")
  void testSaldoCuentaDev() {
    boolean esDev = "dev".equals(System.getProperty("ENV"));
    assumeTrue(esDev);
    assertNotNull(account.getBalance());
    assertEquals(1000.12345, account.getBalance().doubleValue());
    assertFalse(account.getBalance().compareTo(BigDecimal.ZERO) < 0);
    assertTrue(account.getBalance().compareTo(BigDecimal.ZERO) > 0);
  }

  @Test
  @DisplayName("test Saldo Cuenta Dev 2")
  void testSaldoCuentaDev2() {
    boolean esDev = "dev".equals(System.getProperty("ENV"));
    assumingThat(esDev, () -> {
      assertNotNull(account.getBalance());
      assertEquals(1000.12345, account.getBalance().doubleValue());
    });
    assertFalse(account.getBalance().compareTo(BigDecimal.ZERO) < 0);
    assertTrue(account.getBalance().compareTo(BigDecimal.ZERO) > 0);
  }

  @DisplayName("Probando Debito Cuenta Repetir!")
  @RepeatedTest(value = 5, name = "{displayName} - Repetición numero {currentRepetition} de {totalRepetitions}")
  void testDebitoCuentaRepetir(RepetitionInfo info) {
    if (info.getCurrentRepetition() == 3) {
      System.out.println("estamos en la repeticion " + info.getCurrentRepetition());
    }
    account.debit(new BigDecimal(100));
    assertNotNull(account.getBalance());
    assertEquals(900, account.getBalance().intValue());
    assertEquals("900.12345", account.getBalance().toPlainString());
  }

  @Tag("param")
  @Nested
  class PruebasParametrizadasTest {

    @ParameterizedTest(name = "numero {index} ejecutando con valor {0} - {argumentsWithNames}")
    @ValueSource(strings = { "100", "200", "300", "500", "700", "1000.12345" })
    void testDebitoCuentaValueSource(String monto) {
      account.debit(new BigDecimal(monto));
      assertNotNull(account.getBalance());
      assertTrue(account.getBalance().compareTo(BigDecimal.ZERO) > 0);
    }

    @ParameterizedTest(name = "numero {index} ejecutando con valor {0} - {argumentsWithNames}")
    @CsvSource({ "1,100", "2,200", "3,300", "4,500", "5,700", "6,1000.12345" })
    void testDebitoCuentaCsvSource(String index, String monto) {
      System.out.println(index + " -> " + monto);
      account.debit(new BigDecimal(monto));
      assertNotNull(account.getBalance());
      assertTrue(account.getBalance().compareTo(BigDecimal.ZERO) > 0);
    }

    @ParameterizedTest(name = "numero {index} ejecutando con valor {0} - {argumentsWithNames}")
    @CsvSource({ "200,100,John,Andres", "250,200,Pepe,Pepe", "300,300,maria,Maria", "510,500,Pepa,Pepa",
        "750,700,Lucas,Luca", "1000.12345,1000.12345,Cata,Cata" })
    void testDebitoCuentaCsvSource2(String saldo, String monto, String esperado, String actual) {
      testReporter.publishEntry(saldo + " -> " + monto);
      account.setBalance(new BigDecimal(saldo));
      account.debit(new BigDecimal(monto));
      account.setPerson(actual);

      assertNotNull(account.getBalance());
      assertNotNull(account.getPerson());
      assertEquals(esperado, actual);
      assertTrue(account.getBalance().compareTo(BigDecimal.ZERO) > 0);
    }

    @ParameterizedTest(name = "numero {index} ejecutando con valor {0} - {argumentsWithNames}")
    @CsvFileSource(resources = "/data.csv")
    void testDebitoCuentaCsvFileSource(String monto) {
      account.debit(new BigDecimal(monto));
      assertNotNull(account.getBalance());
      assertTrue(account.getBalance().compareTo(BigDecimal.ZERO) > 0);
    }

    @ParameterizedTest(name = "numero {index} ejecutando con valor {0} - {argumentsWithNames}")
    @CsvFileSource(resources = "/data2.csv")
    void testDebitoCuentaCsvFileSource2(String saldo, String monto, String esperado, String actual) {
      account.setBalance(new BigDecimal(saldo));
      account.debit(new BigDecimal(monto));
      account.setPerson(actual);

      assertNotNull(account.getBalance());
      assertNotNull(account.getPerson());
      assertEquals(esperado, actual);

      assertTrue(account.getBalance().compareTo(BigDecimal.ZERO) > 0);
    }

  }

  @Tag("param")
  @ParameterizedTest(name = "numero {index} ejecutando con valor {0} - {argumentsWithNames}")
  @MethodSource("montoList")
  void testDebitoCuentaMethodSource(String monto) {
    account.debit(new BigDecimal(monto));
    assertNotNull(account.getBalance());
    assertTrue(account.getBalance().compareTo(BigDecimal.ZERO) > 0, () -> {
      testReporter.publishEntry("El saldo de la cuenta tiene que ser mayor que 0");
      return "El saldo de la cuenta tiene que ser mayor que 0";
    });
  }

  static List<String> montoList() {
    return Arrays.asList("100", "200", "300", "500", "700", "1000.12345");
  }

  @Nested
  @Tag("timeout")
  class EjemploTimeoutTest {
    @Test
    @Timeout(1)
    void pruebaTimeout() throws InterruptedException {
      TimeUnit.MILLISECONDS.sleep(100);
    }

    @Test
    @Timeout(value = 1000, unit = TimeUnit.MILLISECONDS)
    void pruebaTimeout2() throws InterruptedException {
      TimeUnit.MILLISECONDS.sleep(900);
    }

    @Test
    void testTimeoutAssertions() {
      assertTimeout(Duration.ofSeconds(5), () -> {
        TimeUnit.MILLISECONDS.sleep(4000);
      });
    }
  }

}
