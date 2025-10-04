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
import static moe.yushi.authlibinjector.util.IOUtils.removeNewLines;
import java.io.UncheckedIOException;
import java.security.GeneralSecurityException;
import java.security.KeyFactory;
import java.security.PublicKey;
import java.security.spec.X509EncodedKeySpec;
import java.util.Base64;

/**
 * 公钥（PublicKey）相关工具。
 * <p>
 * 提供 PEM/X509 格式解析与签名公钥解析（RSA）。异常统一封装为 UncheckedIOException。
 */
public final class KeyUtils {

	/**
	 * 解码 PEM 格式的 PublicKey 文本为 DER 编码字节数组。
	 *
	 * @param pem PEM 文本，包含 -----BEGIN/END PUBLIC KEY----- 包围
	 * @return X509 编码（DER）的公钥字节
	 * @throws IllegalArgumentException 当格式不正确
	 */
	public static byte[] decodePEMPublicKey(String pem) throws IllegalArgumentException {
		pem = removeNewLines(pem);
		final String header = "-----BEGIN PUBLIC KEY-----";
		final String end = "-----END PUBLIC KEY-----";
		if (pem.startsWith(header) && pem.endsWith(end)) {
			return Base64.getDecoder()
					.decode(pem.substring(header.length(), pem.length() - end.length()));
		} else {
			throw new IllegalArgumentException("Bad key format");
		}
	}

	/**
	 * 解析 X509（DER）编码的公钥字节为 RSA PublicKey。
	 *
	 * @param encodedKey X509-encoded 公钥字节
	 * @return PublicKey 实例
	 * @throws GeneralSecurityException 当解析失败
	 */
	public static PublicKey parseX509PublicKey(byte[] encodedKey) throws GeneralSecurityException {
		return KeyFactory.getInstance("RSA").generatePublic(new X509EncodedKeySpec(encodedKey));
	}

	/**
	 * 解析签名用 PublicKey（PEM 文本，RSA）。
	 *
	 * @param pem PEM 文本
	 * @return PublicKey 实例
	 * @throws UncheckedIOException 当格式不正确或算法错误时
	 */
	public static PublicKey parseSignaturePublicKey(String pem) throws UncheckedIOException {
		try {
			return parseX509PublicKey(decodePEMPublicKey(pem));
		} catch (IllegalArgumentException | GeneralSecurityException e) {
			throw newUncheckedIOException("Bad signature public key", e);
		}
	}

	private KeyUtils() {}

}
