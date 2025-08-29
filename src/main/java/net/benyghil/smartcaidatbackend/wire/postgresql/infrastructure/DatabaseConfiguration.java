package net.benyghil.smartcaidatbackend.wire.postgresql.infrastructure;

import org.springframework.context.annotation.Configuration;
import org.springframework.data.jpa.repository.config.EnableJpaAuditing;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;
import org.springframework.transaction.annotation.EnableTransactionManagement;

@Configuration
@EnableTransactionManagement /*Enabling @transactional()*/
@EnableJpaRepositories(basePackages = {"net.benyghil.smartcaidatbackend"}) /*enable any Repositories exist in this package*/
@EnableJpaAuditing /*auditing dates (createdAt, lastModified...*/
public class DatabaseConfiguration {
}
