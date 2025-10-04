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
/*
 * This file was originally from <https://github.com/apache/avro/blob/2bbb99602e9e925058ead86fc8ac4e27055b05d6/lang/java/avro/src/main/java/org/apache/avro/util/WeakIdentityHashMap.java>
 */
/*
 * Licensed to the Apache Software Foundation (ASF) under one
 * or more contributor license agreements. See the NOTICE file
 * distributed with this work for additional information
 * regarding copyright ownership. The ASF licenses this file
 * to you under the Apache License, Version 2.0 (the
 * "License"); you may not use this file except in compliance
 * with the License. You may obtain a copy of the License at
 *
 * http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing,
 * software distributed under the License is distributed on an
 * "AS IS" BASIS, WITHOUT WARRANTIES OR CONDITIONS OF ANY
 * KIND, either express or implied. See the License for the
 * specific language governing permissions and limitations
 * under the License.
 */
package moe.yushi.authlibinjector.util;

import java.lang.ref.ReferenceQueue;
import java.lang.ref.WeakReference;
import java.util.Collection;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

/**
 * 基于弱引用（WeakReference）与引用相等（identity equality）语义的 Map 实现。
 * <p>
 * 行为等同于 WeakHashMap + IdentityHashMap 的组合：
 * - Key 使用引用相等（==）比较，而非 equals()；
 * - Key 仅以弱引用方式持有，被 GC 回收后会自动从 Map 中移除；
 * - 适用于以对象身份作为 Key 的缓存等场景。
 * <p>
 * 注意事项：
 * - 这不是通用 Map 实现（不遵循 equals 语义），仅在确需 reference-equality 的少数场景使用；
 * - 非线程安全，如需并发访问请自行加锁或外部包装。
 */
@SuppressWarnings("unchecked")
public class WeakIdentityHashMap<K, V> implements Map<K, V> {
	private final ReferenceQueue<K> queue = new ReferenceQueue<>();
	private Map<IdentityWeakReference, V> backingStore = new HashMap<>();

	public WeakIdentityHashMap() {
	}

	@Override
	public void clear() {
		backingStore.clear();
		reap();
	}

	@Override
	public boolean containsKey(Object key) {
		reap();
		return backingStore.containsKey(new IdentityWeakReference(key));
	}

	@SuppressWarnings("unlikely-arg-type")
	@Override
	public boolean containsValue(Object value) {
		reap();
		return backingStore.containsValue(value);
	}

	@Override
	public Set<Map.Entry<K, V>> entrySet() {
		reap();
		Set<Map.Entry<K, V>> ret = new HashSet<>();
		for (Map.Entry<IdentityWeakReference, V> ref : backingStore.entrySet()) {
			final K key = ref.getKey().get();
			final V value = ref.getValue();
			Map.Entry<K, V> entry = new Map.Entry<K, V>() {
				@Override
				public K getKey() {
					return key;
				}

				@Override
				public V getValue() {
					return value;
				}

				@Override
				public V setValue(V value) {
					throw new UnsupportedOperationException();
				}
			};
			ret.add(entry);
		}
		return Collections.unmodifiableSet(ret);
	}

	@Override
	public Set<K> keySet() {
		reap();
		Set<K> ret = new HashSet<>();
		for (IdentityWeakReference ref : backingStore.keySet()) {
			ret.add(ref.get());
		}
		return Collections.unmodifiableSet(ret);
	}

	@Override
	public boolean equals(Object o) {
		if (!(o instanceof WeakIdentityHashMap)) {
			return false;
		}
		return backingStore.equals(((WeakIdentityHashMap<?, ?>) o).backingStore);
	}

	@Override
	public V get(Object key) {
		reap();
		return backingStore.get(new IdentityWeakReference(key));
	}

	@Override
	public V put(K key, V value) {
		reap();
		return backingStore.put(new IdentityWeakReference(key), value);
	}

	@Override
	public int hashCode() {
		reap();
		return backingStore.hashCode();
	}

	@Override
	public boolean isEmpty() {
		reap();
		return backingStore.isEmpty();
	}

	@Override
	public void putAll(Map<? extends K, ? extends V> t) {
		throw new UnsupportedOperationException();
	}

	@Override
	public V remove(Object key) {
		reap();
		return backingStore.remove(new IdentityWeakReference(key));
	}

	@Override
	public int size() {
		reap();
		return backingStore.size();
	}

	@Override
	public Collection<V> values() {
		reap();
		return backingStore.values();
	}

	private synchronized void reap() {
		Object zombie = queue.poll();

		while (zombie != null) {
			IdentityWeakReference victim = (IdentityWeakReference) zombie;
			backingStore.remove(victim);
			zombie = queue.poll();
		}
	}

	class IdentityWeakReference extends WeakReference<K> {
		int hash;

		IdentityWeakReference(Object obj) {
			super((K) obj, queue);
			hash = System.identityHashCode(obj);
		}

		@Override
		public int hashCode() {
			return hash;
		}

		@Override
		public boolean equals(Object o) {
			if (this == o) {
				return true;
			}
			if (!(o instanceof WeakIdentityHashMap.IdentityWeakReference)) {
				return false;
			}
			IdentityWeakReference ref = (IdentityWeakReference) o;
			if (this.get() == ref.get()) {
				return true;
			}
			return false;
		}
	}
}
