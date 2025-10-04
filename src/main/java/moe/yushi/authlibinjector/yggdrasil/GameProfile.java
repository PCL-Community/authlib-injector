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

import java.util.Map;
import java.util.UUID;

/**
 * 表示 Yggdrasil 返回的 GameProfile 对象。
 * <p>
 * 包含玩家 UUID、名称以及一组属性（如 textures）。
 */
public class GameProfile {

	/**
	 * 属性值，包含 base64 的 value 与可选的 signature。
	 */
	public static class PropertyValue {
		/** 属性值（通常为 Base64 编码的 JSON）。 */
		public String value;
		/** 属性签名（当 withSignature=true 且服务端支持签名时存在）。 */
		public String signature;
	}

	/** 玩家 UUID。 */
	public UUID id;
	/** 玩家名称。 */
	public String name;
	/** 属性映射，key 为属性名（如 "textures"）。 */
	public Map<String, PropertyValue> properties;
}
