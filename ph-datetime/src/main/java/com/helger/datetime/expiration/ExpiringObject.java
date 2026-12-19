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
package com.helger.datetime.expiration;

import java.time.Duration;
import java.time.LocalDateTime;

import org.jspecify.annotations.NonNull;
import org.jspecify.annotations.Nullable;

import com.helger.annotation.concurrent.Immutable;
import com.helger.base.enforce.ValueEnforcer;
import com.helger.base.tostring.ToStringGenerator;
import com.helger.datetime.helper.PDTFactory;

/**
 * An object that can expire.
 *
 * @author Philip Helger
 * @param <DATATYPE>
 *        The data type of the object that can expire.
 * @since 11.2.0
 */
@Immutable
public class ExpiringObject <DATATYPE> implements IExpirable
{
  private final DATATYPE m_aObj;
  private final LocalDateTime m_aExpirationDT;

  /**
   * Constructor
   *
   * @param aObj
   *        The object it's all about. May be <code>null</code>.
   * @param aExpirationDT
   *        The expiration date time. May be <code>null</code> if no expiration is defined for this
   *        object. Since 12.3.0 this may be <code>null</code>; previously it had to be
   *        non-<code>null</code>.
   */
  public ExpiringObject (@Nullable final DATATYPE aObj, @Nullable final LocalDateTime aExpirationDT)
  {
    m_aObj = aObj;
    m_aExpirationDT = aExpirationDT;
  }

  /**
   * @return The object it is all about. May be <code>null</code>.
   */
  @Nullable
  public final DATATYPE getObject ()
  {
    return m_aObj;
  }

  /**
   * @return The expiration date time of this object, or <code>null</code> if no expiration is
   *         defined.
   */
  @Override
  @Nullable
  public final LocalDateTime getExpirationDateTime ()
  {
    return m_aExpirationDT;
  }

  @Override
  public String toString ()
  {
    return new ToStringGenerator (null).append ("Object", m_aObj)
                                       .append ("ExpirationDT", m_aExpirationDT)
                                       .getToString ();
  }

  /**
   * Create a new expiring object from the provided object and a duration-
   *
   * @param <DATATYPE>
   *        The data type of the object that can expire.
   * @param aObj
   *        The object it's all about. May be <code>null</code>.
   * @param aValidityDuration
   *        The validity duration of the object. Must be positive and not <code>null</code>.
   * @return Never <code>null</code>.
   */
  @NonNull
  public static <DATATYPE> ExpiringObject <DATATYPE> ofDuration (@Nullable final DATATYPE aObj,
                                                                 @NonNull final Duration aValidityDuration)
  {
    ValueEnforcer.notNull (aValidityDuration, "ValidityDuration");
    ValueEnforcer.isFalse (aValidityDuration::isNegative, "ValidityDuration must not be negative");

    return new ExpiringObject <> (aObj, PDTFactory.getCurrentLocalDateTime ().plus (aValidityDuration));
  }
}
