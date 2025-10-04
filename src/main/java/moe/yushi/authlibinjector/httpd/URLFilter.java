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
package moe.yushi.authlibinjector.httpd;

import java.io.IOException;
import java.util.Optional;

import moe.yushi.authlibinjector.internal.fi.iki.elonen.IHTTPSession;
import moe.yushi.authlibinjector.internal.fi.iki.elonen.Response;

/**
 * URL 过滤器，负责在字节码层面筛选并拦截需要处理的请求。
 * <p>
 * 当过滤器声明可处理某个域名后，发往该域名的请求会优先由过滤器处理；若最终未处理，将回退到反向代理原始 URL。
 */
public interface URLFilter {

	/**
	 * 判断过滤器是否“可能”对指定域名感兴趣。
	 * <p>
	 * 若返回 true，该域名的请求会被优先拦截，并在收到请求时调用 {@link #handle(String, String, IHTTPSession)}。
	 * 若 {@code handle()} 最终返回 Optional.empty()，请求将被反向代理到原始 URL。
	 *
	 * @param domain 目标域名（不含协议）
	 * @return 可能处理则返回 true，否则返回 false
	 */
	boolean canHandle(String domain);
	
	/**
	 * 处理被拦截的请求。
	 *
	 * @param domain 原始 URL 的域名（不含协议）
	 * @param path 原始 URL 的路径（以 / 开头）
	 * @param session HTTP 请求会话（NanoHTTPD IHTTPSession）
	 * @return 若处理则返回 Response；若不处理则返回 Optional.empty()
	 * @throws IOException 处理过程中发生 I/O 错误
	 */
	Optional<Response> handle(String domain, String path, IHTTPSession session) throws IOException;
}
