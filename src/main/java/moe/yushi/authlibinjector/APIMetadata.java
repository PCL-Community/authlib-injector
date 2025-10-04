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

import static java.text.MessageFormat.format;
import static java.util.Collections.emptyList;
import static java.util.Collections.emptyMap;
import static java.util.Collections.unmodifiableList;
import static java.util.Collections.unmodifiableMap;
import static java.util.Objects.requireNonNull;
import static java.util.Optional.ofNullable;
import static java.util.stream.Collectors.toList;
import static moe.yushi.authlibinjector.util.JsonUtils.asJsonArray;
import static moe.yushi.authlibinjector.util.JsonUtils.asJsonObject;
import static moe.yushi.authlibinjector.util.JsonUtils.parseJson;
import java.io.UncheckedIOException;
import java.security.PublicKey;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.TreeMap;
import moe.yushi.authlibinjector.internal.org.json.simple.JSONObject;
import moe.yushi.authlibinjector.util.JsonUtils;
import moe.yushi.authlibinjector.util.KeyUtils;

/**
 * 代表 authentication API 元数据的不可变快照。
 * <p>
 * 本类封装从 API 根路径获取到的元数据，包括 skin domain 白名单、签名 public key 以及 meta 信息。
 * 技术术语均保持为英文（如 API、JSON、PublicKey）。
 */
public class APIMetadata {

	/**
	 * 解析来自 authentication API 的 JSON 元数据并构建 APIMetadata。
	 *
	 * @param apiRoot API 根路径，必须以或最终会补全为斜杠结尾
	 * @param metadataResponse 从 API 获取的原始 JSON 字符串
	 * @return 解析后的 APIMetadata 实例
	 * @throws UncheckedIOException 当 JSON 读取/解析过程中发生 I/O 异常时抛出
	 */
	public static APIMetadata parse(String apiRoot, String metadataResponse) throws UncheckedIOException {
		JSONObject response = asJsonObject(parseJson(metadataResponse));

		List<String> skinDomains =
				ofNullable(response.get("skinDomains"))
						.map(it -> asJsonArray(it).stream()
								.map(JsonUtils::asJsonString)
								.collect(toList()))
						.orElse(emptyList());

		Optional<PublicKey> decodedPublickey =
				ofNullable(response.get("signaturePublickey"))
						.map(JsonUtils::asJsonString)
						.map(KeyUtils::parseSignaturePublicKey);

		Map<String, Object> meta =
				ofNullable(response.get("meta"))
						.map(it -> (Map<String, Object>) new TreeMap<>(asJsonObject(it)))
						.orElse(emptyMap());

		return new APIMetadata(apiRoot, unmodifiableList(skinDomains), unmodifiableMap(meta), decodedPublickey);
	}

	private String apiRoot;
	private List<String> skinDomains;
	private Optional<PublicKey> decodedPublickey;
	private Map<String, Object> meta;

	/**
	 * 创建 APIMetadata。
	 *
	 * @param apiRoot API 根路径
	 * @param skinDomains 允许的 skin 域名列表
	 * @param meta 附加 meta 信息（来自 JSON 的 meta 字段）
	 * @param decodedPublickey 签名用 PublicKey（如果服务端提供）
	 */
	public APIMetadata(String apiRoot, List<String> skinDomains, Map<String, Object> meta, Optional<PublicKey> decodedPublickey) {
		this.apiRoot = requireNonNull(apiRoot);
		this.skinDomains = requireNonNull(skinDomains);
		this.meta = requireNonNull(meta);
		this.decodedPublickey = requireNonNull(decodedPublickey);
	}

	/**
	 * 获取 API 根路径。
	 *
	 * @return API 根路径（结尾带有斜杠）
	 */
	public String getApiRoot() {
		return apiRoot;
	}

	/**
	 * 获取允许的 skin 域名白名单。
	 *
	 * @return skin 域名列表（不可修改）
	 */
	public List<String> getSkinDomains() {
		return skinDomains;
	}

	/**
	 * 获取 meta 附加信息。
	 *
	 * @return meta 键值对（不可修改）
	 */
	public Map<String, Object> getMeta() {
		return meta;
	}

	/**
	 * 获取签名用 PublicKey（如果提供）。
	 *
	 * @return 包含 PublicKey 的 Optional；若服务端未提供则为 Optional.empty()
	 */
	public Optional<PublicKey> getDecodedPublickey() {
		return decodedPublickey;
	}

	/**
	 * 返回便于调试的字符串表示。
	 */
	@Override
	public String toString() {
		return format("APIMetadata [apiRoot={0}, skinDomains={1}, decodedPublickey={2}, meta={3}]", apiRoot, skinDomains, decodedPublickey, meta);
	}
}
