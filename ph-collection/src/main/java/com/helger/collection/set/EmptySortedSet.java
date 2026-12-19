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
package com.helger.collection.set;

import java.util.AbstractSet;
import java.util.Comparator;
import java.util.Iterator;
import java.util.SortedSet;

import org.jspecify.annotations.NonNull;
import org.jspecify.annotations.Nullable;

import com.helger.annotation.Nonnegative;
import com.helger.annotation.concurrent.Immutable;
import com.helger.annotation.style.CodingStyleguideUnaware;
import com.helger.collection.base.EmptyIterator;
import com.helger.collection.commons.ICommonsSortedSet;

/**
 * Default implementation of an empty sorted set.
 *
 * @author Philip Helger
 * @param <T>
 *        Content type
 */
@Immutable
public final class EmptySortedSet <T> extends AbstractSet <T> implements ICommonsSortedSet <T>
{
  /**
   * Create a new empty sorted set.
   */
  public EmptySortedSet ()
  {}

  @Override
  @NonNull
  public Iterator <T> iterator ()
  {
    return new EmptyIterator <> ();
  }

  @Override
  @Nonnegative
  public int size ()
  {
    return 0;
  }

  @Override
  public boolean isEmpty ()
  {
    return true;
  }

  @Override
  public boolean contains (final Object obj)
  {
    return false;
  }

  /** {@inheritDoc} */
  @Nullable
  public Comparator <Object> comparator ()
  {
    return null;
  }

  /** {@inheritDoc} */
  @NonNull
  @CodingStyleguideUnaware
  public SortedSet <T> subSet (final Object fromElement, final Object toElement)
  {
    return this;
  }

  /** {@inheritDoc} */
  @NonNull
  @CodingStyleguideUnaware
  public SortedSet <T> headSet (final Object toElement)
  {
    return this;
  }

  /** {@inheritDoc} */
  @NonNull
  @CodingStyleguideUnaware
  public SortedSet <T> tailSet (final Object fromElement)
  {
    return this;
  }

  /** {@inheritDoc} */
  @Nullable
  public T first ()
  {
    return null;
  }

  /** {@inheritDoc} */
  @Nullable
  public T last ()
  {
    return null;
  }

  /**
   * @return This instance since it is immutable and empty. Never <code>null</code>.
   */
  @NonNull
  public EmptySortedSet <T> getClone ()
  {
    return this;
  }
}
