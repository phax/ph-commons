/*
 * Original copyright partially by Apache Software Foundation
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
package com.helger.annotation;

import java.lang.annotation.Documented;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.util.regex.Pattern;

import com.helger.annotation.concurrent.Immutable;
import com.helger.annotation.meta.TypeQualifierValidator;
import com.helger.annotation.meta.When;

/**
 * This annotation is used to denote String values that should always match given pattern.
 * <p>
 * When this annotation is applied to a method it applies to the method return value.
 *
 * @author Findbugs JSR 305
 * @since 12.0.0 in this package
 */
@Documented
@Retention (RetentionPolicy.RUNTIME)
public @interface MatchesPattern
{
  @RegEx
  String value();

  int flags() default 0;

  @Immutable
  static class Checker implements TypeQualifierValidator <MatchesPattern>
  {
    /**
     * Validate whether the provided constant value matches the pattern defined by the annotation.
     *
     * @param annotation
     *        The {@link MatchesPattern} annotation instance. Must not be <code>null</code>.
     * @param value
     *        The constant value to validate.
     * @return {@link When#ALWAYS} if the value matches the pattern, {@link When#NEVER} otherwise.
     */
    public When forConstantValue (final MatchesPattern annotation, final Object value)
    {
      final Pattern p = Pattern.compile (annotation.value (), annotation.flags ());
      if (p.matcher (((String) value)).matches ())
        return When.ALWAYS;
      return When.NEVER;
    }
  }
}
