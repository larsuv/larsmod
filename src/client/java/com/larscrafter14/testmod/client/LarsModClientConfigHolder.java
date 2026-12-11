package com.larscrafter14.testmod.client;

public final class LarsModClientConfigHolder {
	private static LarsModClientConfig config = LarsModClientConfig.load();

	private LarsModClientConfigHolder() {
	}

	public static LarsModClientConfig get() {
		return config;
	}

	public static void set(LarsModClientConfig newConfig) {
		if (newConfig == null) {
			return;
		}

		config = newConfig;
		LarsModClientMod.CONFIG = newConfig;
	}

	public static void save() {
		config.save();
	}

}
