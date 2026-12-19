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
package com.helger.security.password.hash;

import com.helger.annotation.concurrent.Immutable;

/**
 * The recommended implementation of {@link IPasswordHashCreator} that requires a salt and uses the
 * PBKDF2 algorithm with 600000 iterations and 48 bytes hash size, following OWASP 2023
 * guidance.<br>
 * A single creation takes 0,85 seconds on an Mac M4 Pro
 *
 * @author Philip Helger
 * @since 12.2.1
 */
@Immutable
public final class PasswordHashCreatorPBKDF2_SHA256_600000_48 extends AbstractPasswordHashCreatorPBKDF2
{
  public static final String ALGORITHM = "PBKDF2_SHA256_600000_48";
  public static final int PBKDF2_ITERATIONS = 600_000;
  public static final int HASH_BYTE_SIZE = 48;

  /**
   * Constructor using the predefined algorithm name, iterations and hash byte size.
   */
  public PasswordHashCreatorPBKDF2_SHA256_600000_48 ()
  {
    super (ALGORITHM, "PBKDF2WithHmacSHA256", PBKDF2_ITERATIONS, HASH_BYTE_SIZE);
  }
}
