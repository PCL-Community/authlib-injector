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

/**
 * 初始化阶段发生的已知异常。
 * <p>
 * 用于在 bootstrap/agent 初始化流程中指示配置错误、网络异常、参数非法等可预期错误。
 */
public class InitializationException extends RuntimeException {

	/** 创建一个无附加信息的初始化异常。 */
	public InitializationException() {
	}

	/**
	 * 使用底层原因创建异常。
	 *
	 * @param cause 根因异常
	 */
	public InitializationException(Throwable cause) {
		super(cause);
	}
}
