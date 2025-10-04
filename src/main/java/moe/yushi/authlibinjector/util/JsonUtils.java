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
package moe.yushi.authlibinjector.util;

import static moe.yushi.authlibinjector.util.IOUtils.newUncheckedIOException;
import java.io.UncheckedIOException;
import moe.yushi.authlibinjector.internal.org.json.simple.JSONArray;
import moe.yushi.authlibinjector.internal.org.json.simple.JSONObject;
import moe.yushi.authlibinjector.internal.org.json.simple.JSONValue;
import moe.yushi.authlibinjector.internal.org.json.simple.parser.ParseException;

/**
 * JSON 实用工具集，对 json-simple 的薄封装。
 * <p>
 * 提供 parse 与类型断言工具方法，异常统一封装为 UncheckedIOException，便于在 API 层传播。
 */
public final class JsonUtils {

	/**
	 * 解析 JSON 文本为 json-simple 的对象模型。
	 *
	 * @param jsonText JSON 字符串
	 * @return 解析结果（可能是 JSONObject、JSONArray 或基本类型）
	 * @throws UncheckedIOException 当解析失败（语法错误等）
	 */
	public static Object parseJson(String jsonText) throws UncheckedIOException {
		try {
			return JSONValue.parse(jsonText);
		} catch (ParseException e) {
			throw newUncheckedIOException("Invalid JSON", e);
		}
	}

	/**
	 * 将对象断言为 JSONObject 类型，否则抛出 UncheckedIOException。
	 *
	 * @param json 任意对象
	 * @return JSONObject
	 * @throws UncheckedIOException 当类型不匹配
	 */
	public static JSONObject asJsonObject(Object json) throws UncheckedIOException {
		return assertJson(json, JSONObject.class, "an object");
	}

	/**
	 * 将对象断言为 JSONArray 类型，否则抛出 UncheckedIOException。
	 *
	 * @param json 任意对象
	 * @return JSONArray
	 * @throws UncheckedIOException 当类型不匹配
	 */
	public static JSONArray asJsonArray(Object json) throws UncheckedIOException {
		return assertJson(json, JSONArray.class, "an array");
	}

	/**
	 * 将对象断言为 String（JSON string）类型，否则抛出 UncheckedIOException。
	 *
	 * @param json 任意对象
	 * @return 字符串
	 * @throws UncheckedIOException 当类型不匹配
	 */
	public static String asJsonString(Object json) throws UncheckedIOException {
		return assertJson(json, String.class, "a string");
	}

	/**
	 * 断言并转换 JSON 值为指定类型，否则抛出 UncheckedIOException。
	 *
	 * @param <T> 目标类型
	 * @param json JSON 值
	 * @param type 目标 Class
	 * @param message 错误提示（用于拼接异常信息）
	 * @return 转换后的值
	 * @throws UncheckedIOException 当类型不匹配
	 */
	@SuppressWarnings("unchecked")
	private static <T> T assertJson(Object json, Class<T> type, String message) {
		if (type.isInstance(json)) {
			return (T) json;
		}
		throw newUncheckedIOException("Invalid JSON: not " + message + ": " + json);
	}

	private JsonUtils() {}

}
