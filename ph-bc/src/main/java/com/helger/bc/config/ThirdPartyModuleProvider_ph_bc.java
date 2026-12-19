/*
 * Original copyright by Apache Software Foundation
 * Copyright (C) 2017-2026 Philip Helger (www.helger.com)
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
package com.helger.bc.config;

import org.jspecify.annotations.NonNull;

import com.helger.annotation.concurrent.Immutable;
import com.helger.annotation.style.IsSPIImplementation;
import com.helger.base.thirdparty.ELicense;
import com.helger.base.thirdparty.IThirdPartyModule;
import com.helger.base.thirdparty.IThirdPartyModuleProviderSPI;
import com.helger.base.thirdparty.ThirdPartyModule;

/**
 * Implement this SPI interface if your JAR file contains external third party modules.
 *
 * @author Philip Helger
 */
@IsSPIImplementation
@Immutable
public final class ThirdPartyModuleProvider_ph_bc implements IThirdPartyModuleProviderSPI
{
  public static final IThirdPartyModule BOUNCY_CASTLE = ThirdPartyModule.builder ()
                                                                        .displayName ("Bouncy Castle")
                                                                        .copyrightOwner ("Legion of the Bouncy Castle")
                                                                        .license (ELicense.MIT)
                                                                        .version ("1.87")
                                                                        .webSiteUrl ("https://www.bouncycastle.org/")
                                                                        .build ();

  /** {@inheritDoc} */
  @NonNull
  public IThirdPartyModule [] getAllThirdPartyModules ()
  {
    return new IThirdPartyModule [] { BOUNCY_CASTLE };
  }
}
