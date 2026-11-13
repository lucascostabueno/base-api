package br.com.core.base.api.config.multitenancy;

import br.com.core.base.api.common.multitenancy.TenantFilterEnabler;
import org.springframework.beans.factory.config.BeanPostProcessor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.orm.jpa.AbstractEntityManagerFactoryBean;

@Configuration(proxyBeanMethods = false)
public class MultiTenancyConfig {

    @Bean
    public static BeanPostProcessor tenantFilterEntityManagerInitializer() {
        return new BeanPostProcessor() {
            @Override
            public Object postProcessBeforeInitialization(Object bean, String beanName) {
                if (bean instanceof AbstractEntityManagerFactoryBean entityManagerFactoryBean) {
                    entityManagerFactoryBean.setEntityManagerInitializer(new TenantFilterEnabler());
                }
                return bean;
            }
        };
    }
}
