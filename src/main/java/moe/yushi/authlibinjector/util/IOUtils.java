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
package moe.yushi.authlibinjector.util;

import static java.nio.charset.StandardCharsets.UTF_8;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.io.UncheckedIOException;
import java.net.HttpURLConnection;
import java.net.Proxy;
import java.net.URL;

/**
 * IO 实用工具集。
 * <p>
 * 封装常见的 I/O 操作与简单的 HTTP 请求封装。文档整体为中文，技术名词保持英文（HTTP、InputStream、Proxy 等）。
 */
public final class IOUtils {

	/** 默认 JSON Content-Type（UTF-8）。 */
	public static final String CONTENT_TYPE_JSON = "application/json; charset=utf-8";
	/** 默认纯文本 Content-Type（UTF-8）。 */
	public static final String CONTENT_TYPE_TEXT = "text/plain; charset=utf-8";

	private static HttpURLConnection createConnection(String url, Proxy proxy) throws IOException {
		if (proxy == null) {
			return (HttpURLConnection) new URL(url).openConnection();
		} else {
			return (HttpURLConnection) new URL(url).openConnection(proxy);
		}
	}

	/**
	 * 以给定 HTTP 方法请求指定 URL（无 Proxy、无请求体）。
	 *
	 * @param method HTTP 方法（如 GET、POST）
	 * @param url 目标 URL
	 * @return 响应体的字节数组
	 * @throws IOException 网络 I/O 失败时抛出
	 */
	public static byte[] http(String method, String url) throws IOException {
		return http(method, url, null);
	}

	/**
	 * 以给定 HTTP 方法请求指定 URL（可选 Proxy、无请求体）。
	 *
	 * @param method HTTP 方法
	 * @param url 目标 URL
	 * @param proxy 网络代理，为 null 表示直连
	 * @return 响应体的字节数组
	 * @throws IOException 网络 I/O 失败时抛出
	 */
	public static byte[] http(String method, String url, Proxy proxy) throws IOException {
		HttpURLConnection conn = createConnection(url, proxy);
		conn.setRequestMethod(method);
		try (InputStream in = conn.getInputStream()) {
			return asBytes(in);
		}
	}

	/**
	 * 以给定 HTTP 方法请求指定 URL（携带请求体，直连）。
	 *
	 * @param method HTTP 方法
	 * @param url 目标 URL
	 * @param payload 请求体字节
	 * @param contentType Content-Type 头
	 * @return 响应体的字节数组
	 * @throws IOException 网络 I/O 失败时抛出
	 */
	public static byte[] http(String method, String url, byte[] payload, String contentType) throws IOException {
		return http(method, url, payload, contentType, null);
	}

	/**
	 * 以给定 HTTP 方法请求指定 URL（携带请求体，可选 Proxy）。
	 *
	 * @param method HTTP 方法
	 * @param url 目标 URL
	 * @param payload 请求体字节
	 * @param contentType Content-Type 头
	 * @param proxy 网络代理，为 null 表示直连
	 * @return 响应体的字节数组
	 * @throws IOException 网络 I/O 失败时抛出
	 */
	public static byte[] http(String method, String url, byte[] payload, String contentType, Proxy proxy) throws IOException {
		HttpURLConnection conn = createConnection(url, proxy);
		conn.setRequestMethod(method);
		conn.setDoOutput(true);
		conn.setRequestProperty("Content-Type", contentType);
		try (OutputStream out = conn.getOutputStream()) {
			out.write(payload);
		}
		try (InputStream in = conn.getInputStream()) {
			return asBytes(in);
		}
	}

	/**
	 * 读取输入流为字节数组（内部使用 8KB 缓冲区）。
	 *
	 * @param in 输入流（调用方负责关闭或使用 try-with-resources）
	 * @return 输入流的全部内容
	 * @throws IOException 读取失败
	 */
	public static byte[] asBytes(InputStream in) throws IOException {
		ByteArrayOutputStream out = new ByteArrayOutputStream();
		transfer(in, out);
		return out.toByteArray();
	}

	/**
	 * 将输入流的数据拷贝到输出流。
	 *
	 * @param from 源输入流
	 * @param to 目标输出流
	 * @throws IOException 读写失败
	 */
	public static void transfer(InputStream from, OutputStream to) throws IOException {
		byte[] buf = new byte[8192];
		int read;
		while ((read = from.read(buf)) != -1) {
			to.write(buf, 0, read);
		}
	}

	/**
	 * 将字节数组按 UTF-8 解码为字符串。
	 *
	 * @param bytes 字节数组
	 * @return 解码后的字符串
	 */
	public static String asString(byte[] bytes) {
		return new String(bytes, UTF_8);
	}

	/**
	 * 移除字符串中的换行符（\n 与 \r）。
	 *
	 * @param input 输入字符串
	 * @return 去除换行后的字符串
	 */
	public static String removeNewLines(String input) {
		return input.replace("\n", "")
				.replace("\r", "");
	}

	/**
	 * 以给定 message 构造 UncheckedIOException，便于在 API 中传播受检异常。
	 *
	 * @param message 错误信息
	 * @return 封装后的 UncheckedIOException
	 */
	public static UncheckedIOException newUncheckedIOException(String message) throws UncheckedIOException {
		return new UncheckedIOException(new IOException(message));
	}

	/**
	 * 以给定 message 与 cause 构造 UncheckedIOException。
	 *
	 * @param message 错误信息
	 * @param cause 根因异常
	 * @return 封装后的 UncheckedIOException
	 */
	public static UncheckedIOException newUncheckedIOException(String message, Throwable cause) throws UncheckedIOException {
		return new UncheckedIOException(new IOException(message, cause));
	}

	private IOUtils() {}

}
