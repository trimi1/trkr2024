package config;

public class ConfigContainer {
    private final StaticConfig staticConfig;
    private DynamicConfig dynamicConfig;

    public ConfigContainer(StaticConfig staticConfig, DynamicConfig dynamicConfig) {
        this.staticConfig = staticConfig;
        this.dynamicConfig = dynamicConfig;
    }


    public StaticConfig getStaticConfig() {
        return this.staticConfig;
    }

    public DynamicConfig getDynamicConfig() {
        return this.dynamicConfig;
    }

    public void setDynamicConfig(DynamicConfig dynamicConfig) {
        this.dynamicConfig = dynamicConfig;
    }

}
