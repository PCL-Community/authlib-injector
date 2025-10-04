/*
 * Copyright (C) 2019  Haowei Wen <yushijinhun@gmail.com> and contributors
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
package moe.yushi.authlibinjector.yggdrasil;

import java.util.UUID;

/**
 * Yggdrasil API 提供者，给出与 Yggdrasil 兼容服务交互所需的各个 endpoint。
 * <p>
 * 自定义实现可将请求指向第三方 authentication 服务器。
 */
public interface YggdrasilAPIProvider {
	/**
	 * 返回按名称批量查询 UUID 的 API endpoint。
	 *
	 * @return 完整 URL 字符串
	 */
	String queryUUIDsByNames();
	/**
	 * 返回查询指定 UUID 对应 GameProfile 的 API endpoint。
	 *
	 * @param uuid 目标 UUID
	 * @return 完整 URL 字符串
	 */
	String queryProfile(UUID uuid);
}
