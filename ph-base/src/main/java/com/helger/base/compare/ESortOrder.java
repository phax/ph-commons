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
package com.helger.base.compare;

import org.jspecify.annotations.NonNull;
import org.jspecify.annotations.Nullable;

import com.helger.annotation.Nonempty;
import com.helger.annotation.Nonnegative;
import com.helger.base.id.IHasID;
import com.helger.base.lang.EnumHelper;

/**
 * Defines possible sort orders. The default is {@link #ASCENDING} sorting.
 *
 * @author Philip Helger
 */
public enum ESortOrder implements ISortOrderIndicator, IHasID <String>
{
  ASCENDING (1, "asc"),
  DESCENDING (0, "desc");

  /** The default sort order is {@link #ASCENDING} */
  public static final ESortOrder DEFAULT = ASCENDING;

  private final int m_nValue;
  private final String m_sID;

  ESortOrder (@Nonnegative final int nValue, @NonNull @Nonempty final String sID)
  {
    m_nValue = nValue;
    m_sID = sID;
  }

  /**
   * @return The textual ID of this sort order: <code>asc</code> or <code>desc</code>. This is the
   *         representation to be used in textual protocols like HTTP query parameters. Never
   *         <code>null</code> nor empty.
   * @since 12.9.5
   */
  @NonNull
  @Nonempty
  public String getID ()
  {
    return m_sID;
  }

  /**
   * @return The associated value for this sort order. The value can directly be used in compare
   *         methods to multiply the initial return value with this value to have the correct
   *         ordering.
   */
  @Nonnegative
  public int getValue ()
  {
    return m_nValue;
  }

  /**
   * @return The value as a String representation. Never <code>null</code>.
   */
  @NonNull
  public String getValueAsString ()
  {
    return Integer.toString (m_nValue);
  }

  /** {@inheritDoc} */
  public boolean isAscending ()
  {
    return this == ASCENDING;
  }

  /**
   * Get the alternate sort order. If the current sort order is ascending, the result will be
   * descending and if this is descending, the return will be ascending.
   *
   * @return Never <code>null</code>.
   */
  @NonNull
  public ESortOrder getAlternate ()
  {
    return isAscending () ? DESCENDING : ASCENDING;
  }

  /**
   * Get the {@link ESortOrder} matching the provided value, defaulting to {@link #DEFAULT}.
   *
   * @param nValue
   *        The value to search for.
   * @return Never <code>null</code>.
   */
  @NonNull
  public static ESortOrder getFromValueOrDefault (final int nValue)
  {
    return getFromValue (nValue, DEFAULT);
  }

  /**
   * Get the {@link ESortOrder} matching the provided value, with a custom default.
   *
   * @param nValue
   *        The value to search for.
   * @param eDefault
   *        The default value to return if no match is found. May be <code>null</code>.
   * @return The matching enum value or the provided default.
   */
  @Nullable
  public static ESortOrder getFromValue (final int nValue, @Nullable final ESortOrder eDefault)
  {
    if (nValue == ASCENDING.m_nValue)
      return ASCENDING;
    if (nValue == DESCENDING.m_nValue)
      return DESCENDING;
    return eDefault;
  }

  /**
   * Get the {@link ESortOrder} with the provided textual ID. The ID is case sensitive.
   *
   * @param sID
   *        The ID to search for. May be <code>null</code>.
   * @return <code>null</code> if no such sort order exists.
   * @see #getID()
   * @since 12.9.5
   */
  @Nullable
  public static ESortOrder getFromIDOrNull (@Nullable final String sID)
  {
    return EnumHelper.getFromIDOrNull (ESortOrder.class, sID);
  }

  /**
   * Get the {@link ESortOrder} with the provided textual ID, with a custom default. The ID is case
   * sensitive.
   *
   * @param sID
   *        The ID to search for. May be <code>null</code>.
   * @param eDefault
   *        The default value to return if no match is found. May be <code>null</code>.
   * @return The matching enum value or the provided default.
   * @see #getID()
   * @since 12.9.5
   */
  @Nullable
  public static ESortOrder getFromIDOrDefault (@Nullable final String sID, @Nullable final ESortOrder eDefault)
  {
    return EnumHelper.getFromIDOrDefault (ESortOrder.class, sID, eDefault);
  }
}
