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
package com.helger.text.cleanup;

import org.jspecify.annotations.NonNull;

import com.helger.annotation.concurrent.Immutable;
import com.helger.annotation.style.IsSPIImplementation;
import com.helger.base.cleanup.ICleanUpRegistrarSPI;
import com.helger.base.cleanup.ICleanUpRegistry;
import com.helger.text.compare.CollatorHelper;
import com.helger.text.locale.LocaleCache;
import com.helger.text.locale.LocaleHelper;
import com.helger.text.locale.country.CountryCache;
import com.helger.text.locale.language.LanguageCache;
import com.helger.text.resolve.DefaultTextResolver;

/**
 * The sole purpose of this class to clear all caches, that reside in this library.
 *
 * @author Philip Helger
 */
@IsSPIImplementation
@Immutable
public final class TextCleanUpRegistrarSPI implements ICleanUpRegistrarSPI
{
  /**
   * {@inheritDoc}
   */
  public void registerCleanUpAction (@NonNull final ICleanUpRegistry aRegistry)
  {
    aRegistry.registerCleanup (ICleanUpRegistry.PRIORITY_MIN + 300, () -> {
      // Reinitialise singletons to the default values
      if (LocaleCache.isInstantiated ())
        LocaleCache.getInstance ().reinitialize ();
      if (CountryCache.isInstantiated ())
        CountryCache.getInstance ().reinitialize ();
      if (LanguageCache.isInstantiated ())
        LanguageCache.getInstance ().reinitialize ();

      // Clear caches
      if (DefaultTextResolver.isInstantiated ())
        DefaultTextResolver.getInstance ().clearCache ();
      CollatorHelper.clearCache ();
      LocaleHelper.clearCache ();
    });
  }
}
