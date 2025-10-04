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
package moe.yushi.authlibinjector.httpd;

import java.util.Optional;

/**
 * URL 重定向器，用于修改字节码中出现的 URL，使其指向自定义的 authentication 服务器。
 * <p>
 * 实现应为给定的域名与路径返回新的相对路径或完整 URL；若不匹配则返回 Optional.empty()。
 */
public interface URLRedirector {
	/**
	 * 根据给定域名与路径决定是否进行 URL 重定向。
	 *
	 * @param domain 原始 URL 的域名（不含协议）
	 * @param path 原始 URL 的路径（以 / 开头）
	 * @return 新的相对路径或完整 URL；若不处理则返回 Optional.empty()
	 */
	Optional<String> redirect(String domain, String path);
}
