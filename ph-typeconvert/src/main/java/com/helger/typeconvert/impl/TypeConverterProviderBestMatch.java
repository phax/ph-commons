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
package com.helger.typeconvert.impl;

import org.jspecify.annotations.NonNull;
import org.jspecify.annotations.Nullable;

import com.helger.annotation.concurrent.Immutable;
import com.helger.base.reflection.GenericReflection;
import com.helger.typeconvert.ITypeConverter;
import com.helger.typeconvert.ITypeConverterProvider;

/**
 * An type converter provider that tries to provide an exact match before trying fuzzy matches. This
 * should be the preferred type converter provider. Implemented as a singleton.
 *
 * @author Philip Helger
 */
@Immutable
public final class TypeConverterProviderBestMatch implements ITypeConverterProvider
{
  private static final TypeConverterProviderBestMatch INSTANCE = new TypeConverterProviderBestMatch ();

  private TypeConverterProviderBestMatch ()
  {}

  /**
   * @return The singleton instance of this class. Never <code>null</code>.
   */
  @NonNull
  public static TypeConverterProviderBestMatch getInstance ()
  {
    return INSTANCE;
  }

  /** {@inheritDoc} */
  @Nullable
  public ITypeConverter <Object, Object> getTypeConverter (@NonNull final Class <?> aSrcClass,
                                                           @NonNull final Class <?> aDstClass)
  {
    final TypeConverterRegistry aTCR = TypeConverterRegistry.getInstance ();

    // Find exact hit first
    ITypeConverter <?, ?> ret = aTCR.getExactConverter (aSrcClass, aDstClass);
    if (ret == null)
    {
      // No exact match was found -> try rule based converter
      ret = aTCR.getRuleBasedConverter (aSrcClass, aDstClass);
      if (ret == null)
      {
        // No exact match was found -> try fuzzy converter
        ret = aTCR.getFuzzyConverter (aSrcClass, aDstClass);
      }
    }
    return GenericReflection.uncheckedCast (ret);
  }
}
