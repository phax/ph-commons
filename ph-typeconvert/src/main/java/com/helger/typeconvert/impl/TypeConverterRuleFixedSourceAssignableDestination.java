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

import java.util.function.Function;

import org.jspecify.annotations.NonNull;
import org.jspecify.annotations.Nullable;

import com.helger.annotation.concurrent.Immutable;
import com.helger.base.enforce.ValueEnforcer;
import com.helger.base.tostring.ToStringGenerator;

/**
 * Abstract type converter than can convert from a base source class to a destination class. Example
 * from String.class to specific Enum.class
 *
 * @author Philip Helger
 * @param <SRC>
 *        Source type
 * @param <DST>
 *        Destination type
 */
@Immutable
public class TypeConverterRuleFixedSourceAssignableDestination <SRC, DST> extends AbstractTypeConverterRule <SRC, DST>
{
  private final Class <SRC> m_aSrcClass;
  private final Class <DST> m_aDstClass;
  private final Function <? super SRC, ? extends DST> m_aConverter;

  /**
   * Constructor.
   *
   * @param aSrcClass
   *        The fixed source class. May not be <code>null</code>.
   * @param aDstClass
   *        The destination class (including subclasses). May not be <code>null</code>.
   * @param aConverter
   *        The converter function. May not be <code>null</code>.
   */
  public TypeConverterRuleFixedSourceAssignableDestination (@NonNull final Class <SRC> aSrcClass,
                                                            @NonNull final Class <DST> aDstClass,
                                                            @NonNull final Function <? super SRC, ? extends DST> aConverter)
  {
    super (ESubType.FIXED_SRC_ASSIGNABLE_DST);
    m_aSrcClass = ValueEnforcer.notNull (aSrcClass, "SrcClass");
    m_aDstClass = ValueEnforcer.notNull (aDstClass, "DestClass");
    m_aConverter = ValueEnforcer.notNull (aConverter, "Converter");
  }

  /** {@inheritDoc} */
  public final boolean canConvert (@NonNull final Class <?> aSrcClass, @NonNull final Class <?> aDstClass)
  {
    return m_aSrcClass.equals (aSrcClass) && m_aDstClass.isAssignableFrom (aDstClass);
  }

  /**
   * @return The fixed source class. Never <code>null</code>.
   */
  @NonNull
  public final Class <SRC> getSourceClass ()
  {
    return m_aSrcClass;
  }

  /**
   * @return The destination class. Never <code>null</code>.
   */
  @NonNull
  public final Class <DST> getDestinationClass ()
  {
    return m_aDstClass;
  }

  /** {@inheritDoc} */
  @Nullable
  public DST apply (@NonNull final SRC aSource)
  {
    return m_aConverter.apply (aSource);
  }

  @Override
  public String toString ()
  {
    return ToStringGenerator.getDerived (super.toString ())
                            .append ("SrcClass", m_aSrcClass)
                            .append ("DstClass", m_aDstClass)
                            .append ("Converter", m_aConverter)
                            .getToString ();
  }
}
