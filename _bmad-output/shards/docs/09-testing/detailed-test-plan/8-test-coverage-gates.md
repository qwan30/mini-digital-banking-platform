# 8. Test Coverage Gates

JaCoCo is configured in `pom.xml` to enforce minimum coverage as a CI gate. Build fails if any threshold is breached.

```xml
<plugin>
    <groupId>org.jacoco</groupId>
    <artifactId>jacoco-maven-plugin</artifactId>
    <version>0.8.11</version>
    <executions>
        <execution>
            <id>check</id>
            <goals><goal>check</goal></goals>
            <configuration>
                <rules>
                    <rule>
                        <element>PACKAGE</element>
                        <includes>
                            <include>com.minibank.*.service.*</include>
                        </includes>
                        <limits>
                            <limit>
                                <counter>INSTRUCTION</counter>
                                <value>COVEREDRATIO</value>
                                <minimum>0.80</minimum>
                            </limit>
                            <limit>
                                <counter>BRANCH</counter>
                                <value>COVEREDRATIO</value>
                                <minimum>0.75</minimum>
                            </limit>
                        </limits>
                    </rule>
                </rules>
            </configuration>
        </execution>
    </executions>
</plugin>
```

## Coverage Targets by Package

| Package                          | Instruction Coverage | Branch Coverage |
|----------------------------------|----------------------|-----------------|
| `*.service.*` (business logic)   | ≥ 80%                | ≥ 75%           |
| `*.controller.*` (API layer)     | ≥ 70% (via integration tests) | ≥ 65% |
| `*.repository.*` (JPA)          | Not gated (Spring-managed) | —          |
| `*.config.*` (infrastructure)    | Not gated             | —               |

---
