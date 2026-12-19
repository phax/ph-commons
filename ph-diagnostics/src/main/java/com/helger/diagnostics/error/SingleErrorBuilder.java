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
package com.helger.diagnostics.error;

import org.jspecify.annotations.NonNull;

import com.helger.annotation.concurrent.NotThreadSafe;

/**
 * The default builder to build {@link SingleError} instances.
 *
 * @author Philip Helger
 */
@NotThreadSafe
public final class SingleErrorBuilder extends AbstractSingleErrorBuilder <SingleError, SingleErrorBuilder>
{
  /**
   * Default constructor with default error level.
   */
  public SingleErrorBuilder ()
  {}

  /**
   * Constructor copying data from an existing error.
   *
   * @param aError
   *        The error to copy the data from. May not be <code>null</code>.
   */
  public SingleErrorBuilder (@NonNull final IError aError)
  {
    super (aError);
  }

  @Override
  @NonNull
  public SingleError build ()
  {
    if (m_aErrorLevel == null)
      throw new IllegalStateException ("The error level must be provided");

    return new SingleError (this);
  }
}
