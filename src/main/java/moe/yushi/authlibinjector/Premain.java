/*
 * Copyright (C) 2020  Haowei Wen <yushijinhun@gmail.com> and contributors
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU Affero General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 *
 * This program is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 * GNU Affero General Public License for more details.
 *
 * You should have received a copy of the GNU Affero General Public License
 * along with this program.  If not, see <https://www.gnu.org/licenses/>.
 */
package moe.yushi.authlibinjector;

import static moe.yushi.authlibinjector.util.Logging.log;
import static moe.yushi.authlibinjector.util.Logging.Level.DEBUG;
import static moe.yushi.authlibinjector.util.Logging.Level.ERROR;
import static moe.yushi.authlibinjector.util.Logging.Level.INFO;
import java.lang.instrument.Instrumentation;

/**
 * Java Agent 入口类。
 * <p>
 * 提供 JVMTI/Instrumentation 挂载的两个入口：premain 与 agentmain。
 */
public final class Premain {
	private Premain() {}

	/**
	 * JVM 以 -javaagent 方式启动时调用。
	 *
	 * @param arg 传入的 agent 参数（通常为 authentication API URL）
	 * @param instrumentation Java Instrumentation 实例
	 */
	public static void premain(String arg, Instrumentation instrumentation) {
		try {
			initInjector(arg, instrumentation, false);
		} catch (InitializationException e) {
			log(DEBUG, "A known exception has occurred", e);
			System.exit(1);
		} catch (Throwable e) {
			log(ERROR, "An exception has occurred, exiting", e);
			System.exit(1);
		}
	}

	/**
	 * JVM 以 Attach 方式动态加载 agent 时调用。
	 *
	 * @param arg 传入的 agent 参数（通常为 authentication API URL）
	 * @param instrumentation Java Instrumentation 实例
	 */
	public static void agentmain(String arg, Instrumentation instrumentation) {
		try {
			log(INFO, "Launched from agentmain");
			initInjector(arg, instrumentation, true);
		} catch (InitializationException e) {
			log(DEBUG, "A known exception has occurred", e);
		} catch (Throwable e) {
			log(ERROR, "An exception has occurred", e);
		}
	}

	private static void initInjector(String arg, Instrumentation instrumentation, boolean retransform) {
		AuthlibInjector.bootstrap(instrumentation, arg);

		if (retransform) {
			AuthlibInjector.retransformAllClasses();
		}
	}
}
