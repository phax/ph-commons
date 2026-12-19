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

import java.lang.ref.WeakReference;
import java.util.function.Function;

import org.jspecify.annotations.NonNull;

import com.helger.annotation.concurrent.ThreadSafe;
import com.helger.base.enforce.ValueEnforcer;
import com.helger.base.tostring.ToStringGenerator;

/**
 * Abstract type converter than can convert from a base source class to a destination class. Example
 * from Number.class to String.class
 *
 * @author Philip Helger
 * @param <SRC>
 *        Source type
 */
@ThreadSafe ("The destination class remembered by canConvert is stored per thread")
public class TypeConverterRuleFixedSourceAnyDestination <SRC> extends AbstractTypeConverterRule <SRC, Object>
{
  private final Class <SRC> m_aSrcClass;
  private final Function <? super SRC, ? extends Object> m_aInBetweenConverter;
  // The destination class from the last canConvert call of the current thread. The registry
  // returns this rule and the caller applies it in the same thread. Weak, so that the threads of a
  // pool do not keep the class (and its class loader) alive after the last conversion.
  private final ThreadLocal <WeakReference <Class <?>>> m_aEffectiveDstClass = new ThreadLocal <> ();

  /**
   * Constructor.
   *
   * @param aSrcClass
   *        The fixed source class. May not be <code>null</code>.
   * @param aInBetweenConverter
   *        The converter function for the intermediate conversion step. May not be
   *        <code>null</code>.
   */
  public TypeConverterRuleFixedSourceAnyDestination (@NonNull final Class <SRC> aSrcClass,
                                                     @NonNull final Function <? super SRC, ? extends Object> aInBetweenConverter)
  {
    super (ESubType.FIXED_SRC_ANY_DST);
    m_aSrcClass = ValueEnforcer.notNull (aSrcClass, "SrcClass");
    m_aInBetweenConverter = ValueEnforcer.notNull (aInBetweenConverter, "InBetweenConverter");
  }

  /**
   * @return The fixed source class. Never <code>null</code>.
   */
  @NonNull
  public final Class <?> getSourceClass ()
  {
    return m_aSrcClass;
  }

  /** {@inheritDoc} */
  public final boolean canConvert (@NonNull final Class <?> aSrcClass, @NonNull final Class <?> aDstClass)
  {
    // destination class can be anything
    if (!m_aSrcClass.equals (aSrcClass))
      return false;
    // Remember destination class for target conversion
    m_aEffectiveDstClass.set (new WeakReference <> (aDstClass));
    return true;
  }

  @NonNull
  protected Object getInBetweenValue (@NonNull final SRC aSource)
  {
    return m_aInBetweenConverter.apply (aSource);
  }

  /** {@inheritDoc} */
  public final Object apply (@NonNull final SRC aSource)
  {
    // Read it first, as the conversion below may use this rule again in the same thread
    final WeakReference <Class <?>> aDstClassRef = m_aEffectiveDstClass.get ();
    final Class <?> aDstClass = aDstClassRef == null ? null : aDstClassRef.get ();
    final Object aInBetweenValue = getInBetweenValue (aSource);
    return TypeConverter.convert (aInBetweenValue, aDstClass);
  }

  @Override
  public String toString ()
  {
    return ToStringGenerator.getDerived (super.toString ())
                            .append ("SrcClass", m_aSrcClass)
                            .append ("InBetweenConverter", m_aInBetweenConverter)
                            .getToString ();
  }
}
