package fr.formation.selenium.runner;

import org.junit.platform.suite.api.ConfigurationParameter;
import org.junit.platform.suite.api.IncludeEngines;
import org.junit.platform.suite.api.SelectClasspathResource;
import org.junit.platform.suite.api.Suite;

import static io.cucumber.junit.platform.engine.Constants.GLUE_PROPERTY_NAME;
import static io.cucumber.junit.platform.engine.Constants.PLUGIN_PROPERTY_NAME;

/**
 * Point d'entrée Maven/Surefire : exécute tous les fichiers {@code .feature} du classpath
 * avec les step definitions du package {@code fr.formation.selenium.steps}.
 *
 * <pre>
 *   mvn test                                          toutes les features
 *   mvn test -Dcucumber.filter.tags="@smoke"          uniquement le tag @smoke
 *   mvn test -Dbrowser=firefox -Dheadless=true        navigateur/headless (lus par Config)
 * </pre>
 */
@Suite
@IncludeEngines("cucumber")
@SelectClasspathResource("features")
@ConfigurationParameter(key = GLUE_PROPERTY_NAME, value = "fr.formation.selenium.steps")
@ConfigurationParameter(key = PLUGIN_PROPERTY_NAME,
        value = "pretty, html:target/cucumber-report/index.html, json:target/cucumber-report/cucumber.json")
public class RunCucumberTest {
}
