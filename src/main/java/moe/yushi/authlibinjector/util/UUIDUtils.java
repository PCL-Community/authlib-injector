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

import java.util.UUID;

/**
 * UUID 实用工具。
 * <p>
 * 提供带/不带连字符（hyphenated/unsigned）两种 UUID 表示的互转。
 */
public final class UUIDUtils {

	/**
	 * 将标准带连字符的 UUID 转为 32 位不带连字符的字符串表示（unsigned）。
	 *
	 * @param uuid UUID 对象
	 * @return 32 位十六进制字符串
	 */
	public static String toUnsignedUUID(UUID uuid) {
		return uuid.toString().replace("-", "");
	}

	/**
	 * 将 32 位不带连字符的 UUID 字符串还原为标准 UUID 对象。
	 *
	 * @param uuid 32 位十六进制字符串
	 * @return UUID
	 * @throws IllegalArgumentException 当输入不为 32 位时
	 */
	public static UUID fromUnsignedUUID(String uuid) {
		if (uuid.length() == 32) {
			return UUID.fromString(uuid.substring(0, 8) + "-" + uuid.substring(8, 12) + "-" + uuid.substring(12, 16) + "-" + uuid.substring(16, 20) + "-" + uuid.substring(20, 32));
		} else {
			throw new IllegalArgumentException("Invalid UUID: " + uuid);
		}
	}
	private UUIDUtils() {
	}
}
