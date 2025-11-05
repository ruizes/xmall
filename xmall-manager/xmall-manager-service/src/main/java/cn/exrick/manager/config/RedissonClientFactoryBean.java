package cn.exrick.manager.config;

import org.redisson.Redisson;
import org.redisson.api.RedissonClient;
import org.redisson.config.Config;
import org.redisson.config.SingleServerConfig;
import org.springframework.beans.factory.FactoryBean;

/**
 * Redisson客户端工厂类
 * @author Exrick
 */
public class RedissonClientFactoryBean implements FactoryBean<RedissonClient> {

    private String address;

    public void setAddress(String address) {
        this.address = address;
    }

    @Override
    public RedissonClient getObject() throws Exception {
        Config config = new Config();
        SingleServerConfig singleServerConfig = config.useSingleServer();
        singleServerConfig.setAddress(address);
        return Redisson.create(config);
    }

    @Override
    public Class<?> getObjectType() {
        return RedissonClient.class;
    }

    @Override
    public boolean isSingleton() {
        return true;
    }
}