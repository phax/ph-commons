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
package com.helger.security.authentication.credentials;

import java.util.Locale;

import org.jspecify.annotations.NonNull;
import org.jspecify.annotations.Nullable;

import com.helger.annotation.Nonempty;
import com.helger.annotation.concurrent.Immutable;
import com.helger.annotation.style.ReturnsMutableCopy;
import com.helger.base.enforce.ValueEnforcer;
import com.helger.base.string.StringImplode;
import com.helger.base.tostring.ToStringGenerator;
import com.helger.collection.commons.CommonsArrayList;
import com.helger.collection.commons.ICommonsList;

/**
 * An implementation of {@link ICredentialValidationResult} that uses multiple
 * ICredentialValidationResult instances.
 *
 * @author Philip Helger
 */
@Immutable
public class CredentialValidationResultList implements ICredentialValidationResult
{
  private final ICommonsList <ICredentialValidationResult> m_aResults;
  private final boolean m_bFailure;

  /**
   * Constructor with multiple results
   *
   * @param aResults
   *        The collection of results. May neither be <code>null</code> nor empty.
   */
  public CredentialValidationResultList (@NonNull @Nonempty final Iterable <? extends ICredentialValidationResult> aResults)
  {
    ValueEnforcer.notEmpty (aResults, "Results");
    m_aResults = new CommonsArrayList <> (aResults);
    m_bFailure = m_aResults.containsAny (ICredentialValidationResult::isFailure);
  }

  /**
   * @return A copy of all contained validation results. Never <code>null</code>.
   */
  @NonNull
  @ReturnsMutableCopy
  public final ICommonsList <ICredentialValidationResult> getResults ()
  {
    return m_aResults.getClone ();
  }

  /**
   * @return <code>true</code> if none of the contained results indicate a failure,
   *         <code>false</code> if at least one result is a failure.
   */
  public boolean isSuccess ()
  {
    return !m_bFailure;
  }

  /**
   * @return <code>true</code> if at least one contained result indicates a failure,
   *         <code>false</code> if all results are successful.
   */
  @Override
  public boolean isFailure ()
  {
    return m_bFailure;
  }

  /**
   * {@inheritDoc}
   */
  @Nullable
  public String getDisplayText (@NonNull final Locale aDisplayLocale)
  {
    return StringImplode.getImplodedMapped ('\n', m_aResults, x -> x.getDisplayText (aDisplayLocale));
  }

  @Override
  public String toString ()
  {
    return new ToStringGenerator (this).append ("Results", m_aResults).append ("Failure", m_bFailure).getToString ();
  }
}
