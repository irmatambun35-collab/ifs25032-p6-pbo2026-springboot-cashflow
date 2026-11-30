package org.delcom.ifs25032springbootcashflow.config;

import org.delcom.ifs25032springbootcashflow.adapter.ai.OpenAiFinanceService;
import org.delcom.ifs25032springbootcashflow.adapter.presenter.FinancePresenter;
import org.delcom.ifs25032springbootcashflow.adapter.repository.*;
import org.delcom.ifs25032springbootcashflow.adapter.storage.FileStorage;
import org.delcom.ifs25032springbootcashflow.domain.repository.*;
import org.delcom.ifs25032springbootcashflow.usecase.*;
import javax.sql.DataSource;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

@Configuration
public class AppConfig {
    @Bean
    public IUserRepository userRepository(DataSource ds) {
        SchemaInitializer.initialize(ds);
        return new JdbcUserRepository(ds);
    }

    @Bean
    public ITransactionRepository transactionRepository(DataSource ds, IUserRepository usersFirst) {
        return new JdbcTransactionRepository(ds);
    }

    @Bean
    public IFinanceAiService financeAiService(@Value("${OPENAI_ENDPOINT:}") String endpoint,
                                              @Value("${OPENAI_KEY:}") String key,
                                              @Value("${OPENAI_MODEL:}") String model) {
        return new OpenAiFinanceService(endpoint, key, model);
    }

    @Bean public AuthUseCase authUseCase(IUserRepository r) { return new AuthUseCase(r); }
    @Bean public UserUseCase userUseCase(IUserRepository r) { return new UserUseCase(r); }
    @Bean public FinanceUseCase financeUseCase(ITransactionRepository r) { return new FinanceUseCase(r); }
    @Bean public FinanceAiUseCase financeAiUseCase(IFinanceAiService ai, FinanceUseCase f) { return new FinanceAiUseCase(ai, f); }
    @Bean public FinancePresenter financePresenter() { return new FinancePresenter(); }

    @Bean
    public FileStorage fileStorage(@Value("${app.upload-dir}") String uploadDir) { return new FileStorage(uploadDir); }

    @Bean
    public ApplicationRunner seedRootAdmin(AuthUseCase auth, @Value("${app.root-username}") String u,
                                           @Value("${app.root-password}") String p) {
        return args -> auth.ensureRootAdmin(u, p);
    }

    @Bean
    public WebMvcConfigurer uploadsMapping(FileStorage storage) {
        return new WebMvcConfigurer() {
            @Override
            public void addResourceHandlers(ResourceHandlerRegistry registry) {
                registry.addResourceHandler("/uploads/**")
                        .addResourceLocations(storage.root().toUri().toString())
                        .setCachePeriod(3600);
            }
        };
    }
}
