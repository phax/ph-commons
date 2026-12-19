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
package com.helger.base.lang.clazz;

import org.jspecify.annotations.NonNull;
import org.jspecify.annotations.Nullable;

import com.helger.annotation.Nonempty;
import com.helger.annotation.concurrent.Immutable;
import com.helger.annotation.style.PresentForCodeCoverage;
import com.helger.base.string.StringHex;

/**
 * Helper class providing the hex representation of an object's identity hash code address.
 *
 * @author Philip Helger
 */
@Immutable
public final class ObjectHelper
{
  @PresentForCodeCoverage
  private static final ObjectHelper INSTANCE = new ObjectHelper ();

  private ObjectHelper ()
  {}

  /**
   * Get the hex representation of the passed object's address. Note that this method makes no
   * differentiation between 32 and 64 bit architectures. The result is always a hexadecimal value
   * preceded by "0x" and followed by exactly 8 characters.
   *
   * @param aObject
   *        The object who's address is to be retrieved. May be <code>null</code>.
   * @return Depending on the current architecture. Always starting with "0x" and than containing
   *         the address.
   * @see System#identityHashCode(Object)
   */
  @NonNull
  @Nonempty
  public static String getObjectAddress (@Nullable final Object aObject)
  {
    if (aObject == null)
      return "0x00000000";
    return "0x" + StringHex.getHexStringLeadingZero (System.identityHashCode (aObject), 8);
  }

}
