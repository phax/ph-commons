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
package com.helger.jaxb.validation;

import org.jspecify.annotations.Nullable;

import jakarta.xml.bind.ValidationEventHandler;

import com.helger.annotation.concurrent.Immutable;

/**
 * Implementation of {@link IValidationEventHandlerFactory} using a constant
 * {@link jakarta.xml.bind.ValidationEventHandler} object.
 *
 * @author Philip Helger
 */
@Immutable
public class ConstantValidationEventHandlerFactory implements IValidationEventHandlerFactory
{
  private final ValidationEventHandler m_aEventHandler;

  /**
   * Constructor.
   *
   * @param aEventHandler
   *        The constant validation event handler to use. May be <code>null</code>.
   */
  public ConstantValidationEventHandlerFactory (@Nullable final ValidationEventHandler aEventHandler)
  {
    m_aEventHandler = aEventHandler;
  }

  /**
   * @return The constant validation event handler as provided in the constructor. May be
   *         <code>null</code>.
   */
  @Nullable
  public ValidationEventHandler getEventHandler ()
  {
    return m_aEventHandler;
  }

  /**
   * Always returns the constant event handler, ignoring the old event handler.
   *
   * @param aOldEventHandler
   *        The previous event handler. Ignored. May be <code>null</code>.
   * @return The constant validation event handler. May be <code>null</code>.
   */
  @Nullable
  public ValidationEventHandler apply (@Nullable final ValidationEventHandler aOldEventHandler)
  {
    return m_aEventHandler;
  }
}
