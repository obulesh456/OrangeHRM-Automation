package listeners;

import org.testng.IAlterSuiteListener;
import org.testng.xml.XmlGroups;
import org.testng.xml.XmlSuite;
import org.testng.xml.XmlTest;
import utils.LoggerUtils;

import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Lets you pick groups at run time, for any suite file:
 *   mvn test -Dgroups=smoke
 *   mvn test -Dgroups=smoke,regression
 * When -Dgroups is given it replaces the groups written in the suite XML.
 * Registered in the suite XML files (listeners section).
 */
public class GroupsFromCommandLine implements IAlterSuiteListener {

    @Override
    public void alter(List<XmlSuite> suites) {
        String groups = System.getProperty("groups");
        if (groups == null || groups.trim().isEmpty()) {
            return;
        }
        List<String> included = Arrays.stream(groups.split(","))
                .map(String::trim)
                .filter(g -> !g.isEmpty())
                .collect(Collectors.toList());

        for (XmlSuite suite : suites) {
            // clear groups from the XML, then use only the ones from the command line
            for (XmlTest test : suite.getTests()) {
                test.setGroups(new XmlGroups());
            }
            suite.setGroups(new XmlGroups());
            suite.setIncludedGroups(included);
            LoggerUtils.info("Running groups from -Dgroups: " + included + " (suite: " + suite.getName() + ")");
        }
    }
}
