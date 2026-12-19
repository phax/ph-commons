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
package com.helger.collection.commons;

import java.util.Arrays;
import java.util.Collection;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.function.Function;
import java.util.function.Predicate;

import org.jspecify.annotations.NonNull;
import org.jspecify.annotations.Nullable;

import com.helger.annotation.concurrent.ThreadSafe;
import com.helger.annotation.style.ReturnsMutableCopy;

/**
 * A special {@link CommonsCopyOnWriteArrayList} implementation based on {@link ICommonsList}.
 *
 * @author Philip Helger
 * @param <ELEMENTTYPE>
 *        List element type
 */
@ThreadSafe
public class CommonsCopyOnWriteArrayList <ELEMENTTYPE> extends CopyOnWriteArrayList <ELEMENTTYPE> implements
                                         ICommonsList <ELEMENTTYPE>
{
  /**
   * Create a new empty array list.
   */
  public CommonsCopyOnWriteArrayList ()
  {}

  /**
   * Create a new array list that contains the same elements as the provided collection.
   *
   * @param aValues
   *        The collection to copy the elements from. May be <code>null</code>.
   * @see #addAll(Collection)
   */
  public CommonsCopyOnWriteArrayList (@Nullable final Collection <? extends ELEMENTTYPE> aValues)
  {
    if (aValues != null)
      addAll (aValues);
  }

  /**
   * Create a new array list with all provided elements.
   *
   * @param aValues
   *        The iterable from which the elements are copied from. May be <code>null</code>.
   * @see #addAll(Iterable)
   */
  public CommonsCopyOnWriteArrayList (@Nullable final Iterable <? extends ELEMENTTYPE> aValues)
  {
    // Collect all elements first, so that the backing array is copied only once
    if (aValues instanceof final Collection <? extends ELEMENTTYPE> aColl)
      addAll (aColl);
    else
      if (aValues != null)
      {
        final CommonsArrayList <ELEMENTTYPE> aTmp = new CommonsArrayList <> (aValues);
        addAll (aTmp);
      }
  }

  /**
   * Create a new array list with all mapped items of the provided iterable.
   *
   * @param aValues
   *        The iterable from which the elements are copied from. May be <code>null</code>.
   * @param aMapper
   *        The mapping function to be executed for all provided elements. May not be
   *        <code>null</code>.
   * @see #addAllMapped(Iterable, Function)
   * @param <SRCTYPE>
   *        source data type
   */
  public <SRCTYPE> CommonsCopyOnWriteArrayList (@Nullable final Iterable <? extends SRCTYPE> aValues,
                                                @NonNull final Function <? super SRCTYPE, ? extends ELEMENTTYPE> aMapper)
  {
    // Collect all elements first, so that the backing array is copied only once
    final CommonsArrayList <ELEMENTTYPE> aTmp = new CommonsArrayList <> (aValues, aMapper);
    addAll (aTmp);
  }

  /**
   * Create a new array list with an initial capacity of 1 and exactly the provided value, even if
   * it is <code>null</code>.
   *
   * @param aValue
   *        The value to be added. May be <code>null</code>.
   */
  public CommonsCopyOnWriteArrayList (@Nullable final ELEMENTTYPE aValue)
  {
    add (aValue);
  }

  /**
   * Create a new array list that contains the same elements as the provided array.
   *
   * @param aValues
   *        The array to copy the elements from. May be <code>null</code>.
   * @see #addAll(Object...)
   */
  @SafeVarargs
  public CommonsCopyOnWriteArrayList (@Nullable final ELEMENTTYPE... aValues)
  {
    // Add all elements at once, so that the backing array is copied only once
    if (aValues != null)
      addAll (Arrays.asList (aValues));
  }

  /**
   * Create a new array list that contains mapped elements of the provided array.
   *
   * @param aValues
   *        The array to copy the elements from. May be <code>null</code>.
   * @param aMapper
   *        The mapping function to be executed for all provided elements. May not be
   *        <code>null</code>.
   * @see #addAllMapped(Object[], Function)
   * @param <SRCTYPE>
   *        source data type
   */
  public <SRCTYPE> CommonsCopyOnWriteArrayList (@Nullable final SRCTYPE [] aValues,
                                                @NonNull final Function <? super SRCTYPE, ? extends ELEMENTTYPE> aMapper)
  {
    // Collect all elements first, so that the backing array is copied only once
    final CommonsArrayList <ELEMENTTYPE> aTmp = new CommonsArrayList <> (aValues, aMapper);
    addAll (aTmp);
  }

  @Override
  @NonNull
  @ReturnsMutableCopy
  public <T> CommonsCopyOnWriteArrayList <T> createInstance ()
  {
    return new CommonsCopyOnWriteArrayList <> ();
  }

  /**
   * @return A mutable copy of this list. Never <code>null</code>.
   */
  @NonNull
  @ReturnsMutableCopy
  public CommonsCopyOnWriteArrayList <ELEMENTTYPE> getClone ()
  {
    return new CommonsCopyOnWriteArrayList <> (this);
  }

  /**
   * Create a new array list that contains a subset of the provided iterable.<br>
   * Note: this method is a static factory method because the compiler sometimes cannot deduce
   * between {@link Predicate} and {@link Function} and the mapping case occurs more often.
   *
   * @param aValues
   *        The iterable from which the elements are copied from. May be <code>null</code>.
   * @param aFilter
   *        The filter to be applied to check if the element should be added or not.
   * @return The created array list. Never <code>null</code>.
   * @see #addAll(Iterable, Predicate)
   * @since 9.1.3
   * @param <ELEMENTTYPE>
   *        data type of the list
   */
  @NonNull
  @ReturnsMutableCopy
  public static <ELEMENTTYPE> CommonsCopyOnWriteArrayList <ELEMENTTYPE> createFiltered (@Nullable final Iterable <? extends ELEMENTTYPE> aValues,
                                                                                        @Nullable final Predicate <? super ELEMENTTYPE> aFilter)
  {
    // Collect all elements first, so that the backing array is copied only once
    return new CommonsCopyOnWriteArrayList <> (CommonsArrayList.createFiltered (aValues, aFilter));
  }

  /**
   * Create a new array list that contains a subset of the provided iterable. This method filters
   * the elements before they are mapped.<br>
   * Note: this method is a static factory method because the compiler sometimes cannot deduce
   * between {@link Predicate} and {@link Function} and the mapping case occurs more often.
   *
   * @param aValues
   *        The iterable from which the elements are copied from. May be <code>null</code>.
   * @param aFilter
   *        The filter to be applied to check if the element should be added or not.
   * @param aMapper
   *        The mapping function to be executed for all provided elements. May not be
   *        <code>null</code>.
   * @return The created array list. Never <code>null</code>.
   * @see #addAllMapped(Iterable, Predicate, Function)
   * @since 9.1.3
   * @param <SRCTYPE>
   *        source data type
   * @param <ELEMENTTYPE>
   *        final data type of the list
   */
  @NonNull
  @ReturnsMutableCopy
  public static <SRCTYPE, ELEMENTTYPE> CommonsCopyOnWriteArrayList <ELEMENTTYPE> createFiltered (@Nullable final Iterable <? extends SRCTYPE> aValues,
                                                                                                 @Nullable final Predicate <? super SRCTYPE> aFilter,
                                                                                                 @NonNull final Function <? super SRCTYPE, ? extends ELEMENTTYPE> aMapper)
  {
    // Collect all elements first, so that the backing array is copied only once
    return new CommonsCopyOnWriteArrayList <> (CommonsArrayList.createFiltered (aValues, aFilter, aMapper));
  }

  /**
   * Create a new array list that contains a subset of the provided iterable. This method maps the
   * elements before they are filtered.<br>
   * Note: this method is a static factory method because the compiler sometimes cannot deduce
   * between {@link Predicate} and {@link Function} and the mapping case occurs more often.
   *
   * @param aValues
   *        The iterable from which the elements are copied from. May be <code>null</code>.
   * @param aMapper
   *        The mapping function to be executed for all provided elements. May not be
   *        <code>null</code>.
   * @param aFilter
   *        The filter to be applied on the mapped element to check if the element should be added
   *        or not.
   * @return The created array list. Never <code>null</code>.
   * @see #addAllMapped(Iterable, Function, Predicate)
   * @since 9.1.3
   * @param <SRCTYPE>
   *        source data type
   * @param <ELEMENTTYPE>
   *        final data type of the list
   */
  @NonNull
  @ReturnsMutableCopy
  public static <SRCTYPE, ELEMENTTYPE> CommonsCopyOnWriteArrayList <ELEMENTTYPE> createFiltered (@Nullable final Iterable <? extends SRCTYPE> aValues,
                                                                                                 @NonNull final Function <? super SRCTYPE, ? extends ELEMENTTYPE> aMapper,
                                                                                                 @Nullable final Predicate <? super ELEMENTTYPE> aFilter)
  {
    // Collect all elements first, so that the backing array is copied only once
    return new CommonsCopyOnWriteArrayList <> (CommonsArrayList.createFiltered (aValues, aMapper, aFilter));
  }

  /**
   * Create a new array list that contains a subset of the provided array.<br>
   * Note: this method is a static factory method because the compiler sometimes cannot deduce
   * between {@link Predicate} and {@link Function} and the mapping case occurs more often.
   *
   * @param aValues
   *        The array from which the elements are copied from. May be <code>null</code>.
   * @param aFilter
   *        The filter to be applied to check if the element should be added or not.
   * @return The created array list. Never <code>null</code>.
   * @see #addAll(Object[], Predicate)
   * @since 9.1.3
   * @param <ELEMENTTYPE>
   *        data type of the list
   */
  @NonNull
  @ReturnsMutableCopy
  public static <ELEMENTTYPE> CommonsCopyOnWriteArrayList <ELEMENTTYPE> createFiltered (@Nullable final ELEMENTTYPE [] aValues,
                                                                                        @Nullable final Predicate <? super ELEMENTTYPE> aFilter)
  {
    // Collect all elements first, so that the backing array is copied only once
    return new CommonsCopyOnWriteArrayList <> (CommonsArrayList.createFiltered (aValues, aFilter));
  }

  /**
   * Create a new array list that contains a subset of the provided array. This method filters the
   * elements before they are mapped.<br>
   * Note: this method is a static factory method because the compiler sometimes cannot deduce
   * between {@link Predicate} and {@link Function} and the mapping case occurs more often.
   *
   * @param aValues
   *        The array from which the elements are copied from. May be <code>null</code>.
   * @param aFilter
   *        The filter to be applied to check if the element should be added or not.
   * @param aMapper
   *        The mapping function to be executed for all provided elements. May not be
   *        <code>null</code>.
   * @return The created array list. Never <code>null</code>.
   * @see #addAllMapped(Object[], Predicate, Function)
   * @since 9.1.3
   * @param <SRCTYPE>
   *        source data type
   * @param <ELEMENTTYPE>
   *        final data type of the list
   */
  @NonNull
  @ReturnsMutableCopy
  public static <SRCTYPE, ELEMENTTYPE> CommonsCopyOnWriteArrayList <ELEMENTTYPE> createFiltered (@Nullable final SRCTYPE [] aValues,
                                                                                                 @Nullable final Predicate <? super SRCTYPE> aFilter,
                                                                                                 @NonNull final Function <? super SRCTYPE, ? extends ELEMENTTYPE> aMapper)
  {
    // Collect all elements first, so that the backing array is copied only once
    return new CommonsCopyOnWriteArrayList <> (CommonsArrayList.createFiltered (aValues, aFilter, aMapper));
  }

  /**
   * Create a new array list that contains a subset of the provided array. This method maps the
   * elements before they are filtered.<br>
   * Note: this method is a static factory method because the compiler sometimes cannot deduce
   * between {@link Predicate} and {@link Function} and the mapping case occurs more often.
   *
   * @param aValues
   *        The array from which the elements are copied from. May be <code>null</code>.
   * @param aMapper
   *        The mapping function to be executed for all provided elements. May not be
   *        <code>null</code>.
   * @param aFilter
   *        The filter to be applied on the mapped element to check if the element should be added
   *        or not.
   * @return The created array list. Never <code>null</code>.
   * @see #addAllMapped(Iterable, Function, Predicate)
   * @since 9.1.3
   * @param <SRCTYPE>
   *        source data type
   * @param <ELEMENTTYPE>
   *        final data type of the list
   */
  @NonNull
  @ReturnsMutableCopy
  public static <SRCTYPE, ELEMENTTYPE> CommonsCopyOnWriteArrayList <ELEMENTTYPE> createFiltered (@Nullable final SRCTYPE [] aValues,
                                                                                                 @NonNull final Function <? super SRCTYPE, ? extends ELEMENTTYPE> aMapper,
                                                                                                 @Nullable final Predicate <? super ELEMENTTYPE> aFilter)
  {
    // Collect all elements first, so that the backing array is copied only once
    return new CommonsCopyOnWriteArrayList <> (CommonsArrayList.createFiltered (aValues, aMapper, aFilter));
  }
}
