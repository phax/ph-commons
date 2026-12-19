/*
 * Copyright (C) 2014-2026 Philip Helger (www.helger.com)
 * philip[at]helger[dot]com
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *         http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */
package com.helger.tree.singleton;

import org.jspecify.annotations.NonNull;

import com.helger.annotation.concurrent.NotThreadSafe;
import com.helger.scope.singleton.AbstractSessionSingleton;
import com.helger.tree.withid.unique.DefaultTreeWithGlobalUniqueID;

/**
 * Represents a global singleton tree with a unique ID. It basically is a
 * {@link AbstractSessionSingleton} wrapping a {@link DefaultTreeWithGlobalUniqueID} with the same
 * API.
 *
 * @author Philip Helger
 * @param <KEYTYPE>
 *        Tree key type
 * @param <VALUETYPE>
 *        Tree value type
 */
@NotThreadSafe ("Hands out the mutable, unsynchronised internal tree")
public abstract class AbstractSessionSingletonTreeWithUniqueID <KEYTYPE, VALUETYPE> extends AbstractSessionSingleton
                                                               implements
                                                               ITreeWithUniqueIDProxy <KEYTYPE, VALUETYPE>
{
  protected final DefaultTreeWithGlobalUniqueID <KEYTYPE, VALUETYPE> m_aTree = new DefaultTreeWithGlobalUniqueID <> ();

  protected AbstractSessionSingletonTreeWithUniqueID ()
  {}

  /**
   * {@inheritDoc}
   */
  @NonNull
  public final DefaultTreeWithGlobalUniqueID <KEYTYPE, VALUETYPE> getProxyTree ()
  {
    return m_aTree;
  }
}
