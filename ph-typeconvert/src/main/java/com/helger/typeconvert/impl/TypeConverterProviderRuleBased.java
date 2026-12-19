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
 * A rule based type converter provider. Implemented as a singleton.
 *
 * @author Philip Helger
 */
@Immutable
public final class TypeConverterProviderRuleBased implements ITypeConverterProvider
{
  private static final TypeConverterProviderRuleBased INSTANCE = new TypeConverterProviderRuleBased ();

  private TypeConverterProviderRuleBased ()
  {}

  /**
   * @return The singleton instance of this class. Never <code>null</code>.
   */
  @NonNull
  public static TypeConverterProviderRuleBased getInstance ()
  {
    return INSTANCE;
  }

  /** {@inheritDoc} */
  @Nullable
  public ITypeConverter <Object, Object> getTypeConverter (@NonNull final Class <?> aSrcClass,
                                                           @NonNull final Class <?> aDstClass)
  {
    return GenericReflection.uncheckedCast (TypeConverterRegistry.getInstance ()
                                                                 .getRuleBasedConverter (aSrcClass, aDstClass));
  }
}
