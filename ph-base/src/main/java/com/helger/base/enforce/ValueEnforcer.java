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
package com.helger.base.enforce;

import java.math.BigDecimal;
import java.math.BigInteger;
import java.util.Collection;
import java.util.Map;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.function.BooleanSupplier;
import java.util.function.Supplier;

import org.jspecify.annotations.NonNull;
import org.jspecify.annotations.Nullable;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.helger.annotation.Nonnegative;
import com.helger.annotation.concurrent.Immutable;
import com.helger.annotation.style.CodingStyleguideUnaware;
import com.helger.annotation.style.PresentForCodeCoverage;
import com.helger.base.equals.EqualsHelper;

/**
 * This class contains "runtime assertions" utility methods. It works like
 * {@link java.util.Objects#requireNonNull(Object)} but offers many more possibilities.
 *
 * @author Philip Helger
 */
@Immutable
public final class ValueEnforcer
{
  public static final boolean DEFAULT_ENABLED = true;
  private static final AtomicBoolean ENABLED = new AtomicBoolean (DEFAULT_ENABLED);
  private static final Logger LOGGER = LoggerFactory.getLogger (ValueEnforcer.class);

  @PresentForCodeCoverage
  private static final ValueEnforcer INSTANCE = new ValueEnforcer ();

  private ValueEnforcer ()
  {}

  /**
   * @return <code>true</code> if the assertions are enabled, <code>false</code> otherwise. By
   *         default the checks are enabled.
   */
  public static boolean isEnabled ()
  {
    return ENABLED.get ();
  }

  /**
   * Enable or disable the checks. By default checks are enabled.
   *
   * @param bEnabled
   *        <code>true</code> to enable it, <code>false</code> otherwise.
   */
  public static void setEnabled (final boolean bEnabled)
  {
    final boolean bOldEnabled = ENABLED.get ();
    ENABLED.set (bEnabled);
    if (bOldEnabled != bEnabled)
      LOGGER.info ("ValueEnforcer checks are now " + (bEnabled ? "enabled" : "disabled"));
  }

  /**
   * Check that the passed value is <code>true</code>.
   *
   * @param bValue
   *        The value to check.
   * @param sMsg
   *        The message to be emitted in case the value is <code>false</code>
   * @throws IllegalArgumentException
   *         if the passed value is <code>false</code>.
   */
  public static void isTrue (final boolean bValue, @NonNull final String sMsg)
  {
    if (!bValue && isEnabled ())
      isTrue (bValue, () -> sMsg);
  }

  /**
   * Check that the passed value is <code>true</code>.
   *
   * @param bValue
   *        The value to check.
   * @param aMsg
   *        The message to be emitted in case the value is <code>false</code>
   * @throws IllegalArgumentException
   *         if the passed value is <code>false</code>.
   */
  public static void isTrue (final boolean bValue, @NonNull final Supplier <? extends String> aMsg)
  {
    if (!bValue && isEnabled ())
      throw new IllegalArgumentException ("The expression must be true but it is not: " + aMsg.get ());
  }

  /**
   * Check that the passed value is <code>true</code>.
   *
   * @param aValue
   *        The value to check.
   * @param sMsg
   *        The message to be emitted in case the value is <code>false</code>
   * @throws IllegalArgumentException
   *         if the passed value is <code>false</code>.
   */
  public static void isTrue (@NonNull final BooleanSupplier aValue, @NonNull final String sMsg)
  {
    if (isEnabled ())
      if (!aValue.getAsBoolean ())
        throw new IllegalArgumentException ("The expression must be true but it is not: " + sMsg);
  }

  /**
   * Check that the passed value is <code>true</code>.
   *
   * @param aValue
   *        The value to check.
   * @param aMsg
   *        The message to be emitted in case the value is <code>false</code>
   * @throws IllegalArgumentException
   *         if the passed value is <code>false</code>.
   */
  public static void isTrue (@NonNull final BooleanSupplier aValue, @NonNull final Supplier <? extends String> aMsg)
  {
    if (isEnabled ())
      if (!aValue.getAsBoolean ())
        throw new IllegalArgumentException ("The expression must be true but it is not: " + aMsg.get ());
  }

  /**
   * Check that the passed value is <code>false</code>.
   *
   * @param bValue
   *        The value to check.
   * @param sMsg
   *        The message to be emitted in case the value is <code>true</code>
   * @throws IllegalArgumentException
   *         if the passed value is <code>true</code>.
   */
  public static void isFalse (final boolean bValue, @NonNull final String sMsg)
  {
    if (bValue && isEnabled ())
      isFalse (bValue, () -> sMsg);
  }

  /**
   * Check that the passed value is <code>false</code>.
   *
   * @param bValue
   *        The value to check.
   * @param aMsg
   *        The message to be emitted in case the value is <code>true</code>
   * @throws IllegalArgumentException
   *         if the passed value is <code>true</code>.
   */
  public static void isFalse (final boolean bValue, @NonNull final Supplier <? extends String> aMsg)
  {
    if (bValue && isEnabled ())
      throw new IllegalArgumentException ("The expression must be false but it is not: " + aMsg.get ());
  }

  /**
   * Check that the passed value is <code>false</code>.
   *
   * @param aValue
   *        The value to check.
   * @param sMsg
   *        The message to be emitted in case the value is <code>true</code>
   * @throws IllegalArgumentException
   *         if the passed value is <code>true</code>.
   */
  public static void isFalse (@NonNull final BooleanSupplier aValue, @NonNull final String sMsg)
  {
    if (isEnabled ())
      if (aValue.getAsBoolean ())
        throw new IllegalArgumentException ("The expression must be false but it is not: " + sMsg);
  }

  /**
   * Check that the passed value is <code>false</code>.
   *
   * @param aValue
   *        The value to check.
   * @param aMsg
   *        The message to be emitted in case the value is <code>true</code>
   * @throws IllegalArgumentException
   *         if the passed value is <code>true</code>.
   */
  public static void isFalse (@NonNull final BooleanSupplier aValue, @NonNull final Supplier <? extends String> aMsg)
  {
    if (isEnabled ())
      if (aValue.getAsBoolean ())
        throw new IllegalArgumentException ("The expression must be false but it is not: " + aMsg.get ());
  }

  /**
   * Check that the passed value is an instance of the passed class.
   *
   * @param aValue
   *        The value to check. May be <code>null</code>.
   * @param aClass
   *        The class of which the passed value must be an instance. May not be <code>null</code>.
   * @param sMsg
   *        The message to be emitted in case the value is <code>false</code>
   * @throws IllegalArgumentException
   *         if the passed value is not <code>null</code> and not an instance of the passed class.
   * @param <T>
   *        Type to check.
   */
  public static <T> void isInstanceOf (@Nullable final T aValue,
                                       @NonNull final Class <? extends T> aClass,
                                       @NonNull final String sMsg)
  {
    notNull (aClass, "Class");
    if (aValue != null && isEnabled () && !aClass.isInstance (aValue))
      isInstanceOf (aValue, aClass, () -> sMsg);
  }

  /**
   * Check that the passed value is an instance of the passed class.
   *
   * @param aValue
   *        The value to check. May be <code>null</code>.
   * @param aClass
   *        The class of which the passed value must be an instance. May not be <code>null</code>.
   * @param aMsg
   *        The message to be emitted in case the value is <code>false</code>
   * @throws IllegalArgumentException
   *         if the passed value is not <code>null</code> and not an instance of the passed class.
   * @param <T>
   *        Type to check.
   */
  public static <T> void isInstanceOf (@Nullable final T aValue,
                                       @NonNull final Class <? extends T> aClass,
                                       @NonNull final Supplier <? extends String> aMsg)
  {
    notNull (aClass, "Class");
    if (aValue != null && isEnabled () && !aClass.isInstance (aValue))
      throw new IllegalArgumentException (aMsg.get () +
                                          " must be of class " +
                                          aClass.getName () +
                                          " but is of type " +
                                          aValue.getClass ().getName ());
  }

  /**
   * Check that the passed value is not <code>null</code>.
   *
   * @param <T>
   *        Type to be checked and returned
   * @param aValue
   *        The value to check.
   * @param sName
   *        The name of the value (e.g. the parameter name)
   * @return The passed value.
   * @throws NullPointerException
   *         if the passed value is <code>null</code>.
   */
  @NonNull
  public static <T> T notNull (@NonNull final T aValue, @NonNull final String sName)
  {
    if (aValue == null && isEnabled ())
      throw new NullPointerException ("The value of '" + sName + "' may not be null!");
    return aValue;
  }

  /**
   * Check that the passed value is not <code>null</code>.
   *
   * @param <T>
   *        Type to be checked and returned
   * @param aValue
   *        The value to check.
   * @param aName
   *        The name of the value (e.g. the parameter name)
   * @return The passed value.
   * @throws NullPointerException
   *         if the passed value is <code>null</code>.
   */
  @NonNull
  public static <T> T notNull (@NonNull final T aValue, @NonNull final Supplier <? extends String> aName)
  {
    if (aValue == null && isEnabled ())
      throw new NullPointerException ("The value of '" + aName.get () + "' may not be null!");
    return aValue;
  }

  /**
   * Check that the passed value is <code>null</code>.
   *
   * @param aValue
   *        The value to check.
   * @param sName
   *        The name of the value (e.g. the parameter name)
   * @throws IllegalArgumentException
   *         if the passed value is not <code>null</code>.
   */
  public static void isNull (@Nullable final Object aValue, @NonNull final String sName)
  {
    if (aValue != null && isEnabled ())
      isNull (aValue, () -> sName);
  }

  /**
   * Check that the passed value is <code>null</code>.
   *
   * @param aValue
   *        The value to check.
   * @param aName
   *        The name of the value (e.g. the parameter name)
   * @throws IllegalArgumentException
   *         if the passed value is not <code>null</code>.
   */
  public static void isNull (@Nullable final Object aValue, @NonNull final Supplier <? extends String> aName)
  {
    if (aValue != null && isEnabled ())
      throw new IllegalArgumentException ("The value of '" + aName.get () + "' must be null but is " + aValue);
  }

  /**
   * Check that the passed String is neither <code>null</code> nor empty.
   *
   * @param <T>
   *        Type to be checked and returned
   * @param aValue
   *        The String to check.
   * @param sName
   *        The name of the value (e.g. the parameter name)
   * @return The passed value.
   * @throws IllegalArgumentException
   *         if the passed value is empty
   */
  @NonNull
  public static <T extends CharSequence> T notEmpty (@NonNull final T aValue, @NonNull final String sName)
  {
    if ((aValue == null || aValue.length () == 0) && isEnabled ())
      return notEmpty (aValue, () -> sName);
    return aValue;
  }

  /**
   * Check that the passed String is neither <code>null</code> nor empty.
   *
   * @param <T>
   *        Type to be checked and returned
   * @param aValue
   *        The String to check.
   * @param aName
   *        The name of the value (e.g. the parameter name)
   * @return The passed value.
   * @throws IllegalArgumentException
   *         if the passed value is empty
   */
  @NonNull
  public static <T extends CharSequence> T notEmpty (@NonNull final T aValue,
                                                     @NonNull final Supplier <? extends String> aName)
  {
    notNull (aValue, aName);
    if (isEnabled ())
      if (aValue.length () == 0)
        throw new IllegalArgumentException ("The value of the string '" + aName.get () + "' may not be empty!");
    return aValue;
  }

  /**
   * Check that the passed Array is neither <code>null</code> nor empty.
   *
   * @param <T>
   *        Type to be checked and returned
   * @param aValue
   *        The Array to check.
   * @param sName
   *        The name of the value (e.g. the parameter name)
   * @return The passed value.
   * @throws IllegalArgumentException
   *         if the passed value is empty
   */
  @NonNull
  public static <T> T [] notEmpty (@NonNull final T [] aValue, @NonNull final String sName)
  {
    if ((aValue == null || aValue.length == 0) && isEnabled ())
      return notEmpty (aValue, () -> sName);
    return aValue;
  }

  /**
   * Check that the passed Array is neither <code>null</code> nor empty.
   *
   * @param <T>
   *        Type to be checked and returned
   * @param aValue
   *        The Array to check.
   * @param aName
   *        The name of the value (e.g. the parameter name)
   * @return The passed value.
   * @throws IllegalArgumentException
   *         if the passed value is empty
   */
  @NonNull
  public static <T> T [] notEmpty (@NonNull final T [] aValue, @NonNull final Supplier <? extends String> aName)
  {
    notNull (aValue, aName);
    if (isEnabled ())
      if (aValue.length == 0)
        throw new IllegalArgumentException ("The value of the array '" + aName.get () + "' may not be empty!");
    return aValue;
  }

  /**
   * Check that the passed Array is neither <code>null</code> nor empty.
   *
   * @param aValue
   *        The Array to check.
   * @param sName
   *        The name of the value (e.g. the parameter name)
   * @return The passed value.
   * @throws IllegalArgumentException
   *         if the passed value is empty
   */
  public static boolean @NonNull [] notEmpty (final boolean @NonNull [] aValue, @NonNull final String sName)
  {
    if ((aValue == null || aValue.length == 0) && isEnabled ())
      return notEmpty (aValue, () -> sName);
    return aValue;
  }

  /**
   * Check that the passed Array is neither <code>null</code> nor empty.
   *
   * @param aValue
   *        The Array to check.
   * @param aName
   *        The name of the value (e.g. the parameter name)
   * @return The passed value.
   * @throws IllegalArgumentException
   *         if the passed value is empty
   */
  public static boolean @NonNull [] notEmpty (final boolean @NonNull [] aValue, @NonNull final Supplier <? extends String> aName)
  {
    notNull (aValue, aName);
    if (isEnabled ())
      if (aValue.length == 0)
        throw new IllegalArgumentException ("The value of the array '" + aName.get () + "' may not be empty!");
    return aValue;
  }

  /**
   * Check that the passed Array is neither <code>null</code> nor empty.
   *
   * @param aValue
   *        The Array to check.
   * @param sName
   *        The name of the value (e.g. the parameter name)
   * @return The passed value.
   * @throws IllegalArgumentException
   *         if the passed value is empty
   */
  public static byte @NonNull [] notEmpty (final byte @NonNull [] aValue, @NonNull final String sName)
  {
    if ((aValue == null || aValue.length == 0) && isEnabled ())
      return notEmpty (aValue, () -> sName);
    return aValue;
  }

  /**
   * Check that the passed Array is neither <code>null</code> nor empty.
   *
   * @param aValue
   *        The Array to check.
   * @param aName
   *        The name of the value (e.g. the parameter name)
   * @return The passed value.
   * @throws IllegalArgumentException
   *         if the passed value is empty
   */
  public static byte @NonNull [] notEmpty (final byte @NonNull [] aValue, @NonNull final Supplier <? extends String> aName)
  {
    notNull (aValue, aName);
    if (isEnabled ())
      if (aValue.length == 0)
        throw new IllegalArgumentException ("The value of the array '" + aName.get () + "' may not be empty!");
    return aValue;
  }

  /**
   * Check that the passed Array is neither <code>null</code> nor empty.
   *
   * @param aValue
   *        The Array to check.
   * @param sName
   *        The name of the value (e.g. the parameter name)
   * @return The passed value.
   * @throws IllegalArgumentException
   *         if the passed value is empty
   */
  public static char @NonNull [] notEmpty (final char @NonNull [] aValue, @NonNull final String sName)
  {
    if ((aValue == null || aValue.length == 0) && isEnabled ())
      return notEmpty (aValue, () -> sName);
    return aValue;
  }

  /**
   * Check that the passed Array is neither <code>null</code> nor empty.
   *
   * @param aValue
   *        The Array to check.
   * @param aName
   *        The name of the value (e.g. the parameter name)
   * @return The passed value.
   * @throws IllegalArgumentException
   *         if the passed value is empty
   */
  public static char @NonNull [] notEmpty (final char @NonNull [] aValue, @NonNull final Supplier <? extends String> aName)
  {
    notNull (aValue, aName);
    if (isEnabled ())
      if (aValue.length == 0)
        throw new IllegalArgumentException ("The value of the array '" + aName.get () + "' may not be empty!");
    return aValue;
  }

  /**
   * Check that the passed Array is neither <code>null</code> nor empty.
   *
   * @param aValue
   *        The Array to check.
   * @param sName
   *        The name of the value (e.g. the parameter name)
   * @return The passed value.
   * @throws IllegalArgumentException
   *         if the passed value is empty
   */
  public static double @NonNull [] notEmpty (final double @NonNull [] aValue, @NonNull final String sName)
  {
    if ((aValue == null || aValue.length == 0) && isEnabled ())
      return notEmpty (aValue, () -> sName);
    return aValue;
  }

  /**
   * Check that the passed Array is neither <code>null</code> nor empty.
   *
   * @param aValue
   *        The Array to check.
   * @param aName
   *        The name of the value (e.g. the parameter name)
   * @return The passed value.
   * @throws IllegalArgumentException
   *         if the passed value is empty
   */
  public static double @NonNull [] notEmpty (final double @NonNull [] aValue, @NonNull final Supplier <? extends String> aName)
  {
    notNull (aValue, aName);
    if (isEnabled ())
      if (aValue.length == 0)
        throw new IllegalArgumentException ("The value of the array '" + aName.get () + "' may not be empty!");
    return aValue;
  }

  /**
   * Check that the passed Array is neither <code>null</code> nor empty.
   *
   * @param aValue
   *        The Array to check.
   * @param sName
   *        The name of the value (e.g. the parameter name)
   * @return The passed value.
   * @throws IllegalArgumentException
   *         if the passed value is empty
   */
  public static float @NonNull [] notEmpty (final float @NonNull [] aValue, @NonNull final String sName)
  {
    if ((aValue == null || aValue.length == 0) && isEnabled ())
      return notEmpty (aValue, () -> sName);
    return aValue;
  }

  /**
   * Check that the passed Array is neither <code>null</code> nor empty.
   *
   * @param aValue
   *        The Array to check.
   * @param aName
   *        The name of the value (e.g. the parameter name)
   * @return The passed value.
   * @throws IllegalArgumentException
   *         if the passed value is empty
   */
  public static float @NonNull [] notEmpty (final float @NonNull [] aValue, @NonNull final Supplier <? extends String> aName)
  {
    notNull (aValue, aName);
    if (isEnabled ())
      if (aValue.length == 0)
        throw new IllegalArgumentException ("The value of the array '" + aName.get () + "' may not be empty!");
    return aValue;
  }

  /**
   * Check that the passed Array is neither <code>null</code> nor empty.
   *
   * @param aValue
   *        The Array to check.
   * @param sName
   *        The name of the value (e.g. the parameter name)
   * @return The passed value.
   * @throws IllegalArgumentException
   *         if the passed value is empty
   */
  public static int @NonNull [] notEmpty (final int @NonNull [] aValue, @NonNull final String sName)
  {
    if ((aValue == null || aValue.length == 0) && isEnabled ())
      return notEmpty (aValue, () -> sName);
    return aValue;
  }

  /**
   * Check that the passed Array is neither <code>null</code> nor empty.
   *
   * @param aValue
   *        The Array to check.
   * @param aName
   *        The name of the value (e.g. the parameter name)
   * @return The passed value.
   * @throws IllegalArgumentException
   *         if the passed value is empty
   */
  public static int @NonNull [] notEmpty (final int @NonNull [] aValue, @NonNull final Supplier <? extends String> aName)
  {
    notNull (aValue, aName);
    if (isEnabled ())
      if (aValue.length == 0)
        throw new IllegalArgumentException ("The value of the array '" + aName.get () + "' may not be empty!");
    return aValue;
  }

  /**
   * Check that the passed Array is neither <code>null</code> nor empty.
   *
   * @param aValue
   *        The Array to check.
   * @param sName
   *        The name of the value (e.g. the parameter name)
   * @return The passed value.
   * @throws IllegalArgumentException
   *         if the passed value is empty
   */
  public static long @NonNull [] notEmpty (final long @NonNull [] aValue, @NonNull final String sName)
  {
    if ((aValue == null || aValue.length == 0) && isEnabled ())
      return notEmpty (aValue, () -> sName);
    return aValue;
  }

  /**
   * Check that the passed Array is neither <code>null</code> nor empty.
   *
   * @param aValue
   *        The Array to check.
   * @param aName
   *        The name of the value (e.g. the parameter name)
   * @return The passed value.
   * @throws IllegalArgumentException
   *         if the passed value is empty
   */
  public static long @NonNull [] notEmpty (final long @NonNull [] aValue, @NonNull final Supplier <? extends String> aName)
  {
    notNull (aValue, aName);
    if (isEnabled ())
      if (aValue.length == 0)
        throw new IllegalArgumentException ("The value of the array '" + aName.get () + "' may not be empty!");
    return aValue;
  }

  /**
   * Check that the passed Array is neither <code>null</code> nor empty.
   *
   * @param aValue
   *        The Array to check.
   * @param sName
   *        The name of the value (e.g. the parameter name)
   * @return The passed value.
   * @throws IllegalArgumentException
   *         if the passed value is empty
   */
  public static short @NonNull [] notEmpty (final short @NonNull [] aValue, @NonNull final String sName)
  {
    if ((aValue == null || aValue.length == 0) && isEnabled ())
      return notEmpty (aValue, () -> sName);
    return aValue;
  }

  /**
   * Check that the passed Array is neither <code>null</code> nor empty.
   *
   * @param aValue
   *        The Array to check.
   * @param aName
   *        The name of the value (e.g. the parameter name)
   * @return The passed value.
   * @throws IllegalArgumentException
   *         if the passed value is empty
   */
  public static short @NonNull [] notEmpty (final short @NonNull [] aValue, @NonNull final Supplier <? extends String> aName)
  {
    notNull (aValue, aName);
    if (isEnabled ())
      if (aValue.length == 0)
        throw new IllegalArgumentException ("The value of the array '" + aName.get () + "' may not be empty!");
    return aValue;
  }

  /**
   * Check that the passed {@link Collection} is neither <code>null</code> nor empty.
   *
   * @param <T>
   *        Type to be checked and returned
   * @param aValue
   *        The String to check.
   * @param sName
   *        The name of the value (e.g. the parameter name)
   * @return The passed value.
   * @throws IllegalArgumentException
   *         if the passed value is empty
   */
  @NonNull
  @CodingStyleguideUnaware
  public static <T extends Collection <?>> T notEmpty (@NonNull final T aValue, @NonNull final String sName)
  {
    if ((aValue == null || aValue.isEmpty ()) && isEnabled ())
      return notEmpty (aValue, () -> sName);
    return aValue;
  }

  /**
   * Check that the passed {@link Collection} is neither <code>null</code> nor empty.
   *
   * @param <T>
   *        Type to be checked and returned
   * @param aValue
   *        The String to check.
   * @param aName
   *        The name of the value (e.g. the parameter name)
   * @return The passed value.
   * @throws IllegalArgumentException
   *         if the passed value is empty
   */
  @NonNull
  @CodingStyleguideUnaware
  public static <T extends Collection <?>> T notEmpty (@NonNull final T aValue,
                                                       @NonNull final Supplier <? extends String> aName)
  {
    notNull (aValue, aName);
    if (isEnabled ())
      if (aValue.isEmpty ())
        throw new IllegalArgumentException ("The value of the collection '" + aName.get () + "' may not be empty!");
    return aValue;
  }

  /**
   * Check that the passed {@link Iterable} is neither <code>null</code> nor empty.
   *
   * @param <T>
   *        Type to be checked and returned
   * @param aValue
   *        The String to check.
   * @param sName
   *        The name of the value (e.g. the parameter name)
   * @return The passed value.
   * @throws IllegalArgumentException
   *         if the passed value is empty
   */
  @NonNull
  @CodingStyleguideUnaware
  public static <T extends Iterable <?>> T notEmpty (@NonNull final T aValue, @NonNull final String sName)
  {
    notNull (aValue, sName);
    if (isEnabled ())
      if (!aValue.iterator ().hasNext ())
        throw new IllegalArgumentException ("The value of the iterable '" + sName + "' may not be empty!");
    return aValue;
  }

  /**
   * Check that the passed {@link Iterable} is neither <code>null</code> nor empty.
   *
   * @param <T>
   *        Type to be checked and returned
   * @param aValue
   *        The String to check.
   * @param aName
   *        The name of the value (e.g. the parameter name)
   * @return The passed value.
   * @throws IllegalArgumentException
   *         if the passed value is empty
   */
  @NonNull
  @CodingStyleguideUnaware
  public static <T extends Iterable <?>> T notEmpty (@NonNull final T aValue,
                                                     @NonNull final Supplier <? extends String> aName)
  {
    notNull (aValue, aName);
    if (isEnabled ())
      if (!aValue.iterator ().hasNext ())
        throw new IllegalArgumentException ("The value of the iterable '" + aName.get () + "' may not be empty!");
    return aValue;
  }

  /**
   * Check that the passed Collection is neither <code>null</code> nor empty.
   *
   * @param <T>
   *        Type to be checked and returned
   * @param aValue
   *        The String to check.
   * @param sName
   *        The name of the value (e.g. the parameter name)
   * @return The passed value.
   * @throws IllegalArgumentException
   *         if the passed value is empty
   */
  @NonNull
  @CodingStyleguideUnaware
  public static <T extends Map <?, ?>> T notEmpty (@NonNull final T aValue, @NonNull final String sName)
  {
    if ((aValue == null || aValue.isEmpty ()) && isEnabled ())
      return notEmpty (aValue, () -> sName);
    return aValue;
  }

  /**
   * Check that the passed Collection is neither <code>null</code> nor empty.
   *
   * @param <T>
   *        Type to be checked and returned
   * @param aValue
   *        The String to check.
   * @param aName
   *        The name of the value (e.g. the parameter name)
   * @return The passed value.
   * @throws IllegalArgumentException
   *         if the passed value is empty
   */
  @NonNull
  @CodingStyleguideUnaware
  public static <T extends Map <?, ?>> T notEmpty (@NonNull final T aValue,
                                                   @NonNull final Supplier <? extends String> aName)
  {
    notNull (aValue, aName);
    if (isEnabled ())
      if (aValue.isEmpty ())
        throw new IllegalArgumentException ("The value of the map '" + aName.get () + "' may not be empty!");
    return aValue;
  }

  /**
   * Check that the passed Array contains no <code>null</code> value. But the whole array can be
   * <code>null</code> or empty.
   *
   * @param <T>
   *        Type to be checked and returned
   * @param aValue
   *        The Array to check. May be <code>null</code>.
   * @param sName
   *        The name of the value (e.g. the parameter name)
   * @return The passed value. Maybe <code>null</code>.
   * @throws IllegalArgumentException
   *         if the passed value is not empty and a <code>null</code> value is contained
   */
  @Nullable
  public static <T> T [] noNullValue (final T @Nullable [] aValue, @NonNull final String sName)
  {
    if (aValue != null && isEnabled ())
    {
      int nIndex = 0;
      for (final T aItem : aValue)
      {
        if (aItem == null)
          throw new IllegalArgumentException ("Item " + nIndex + " of array '" + sName + "' may not be null!");
        ++nIndex;
      }
    }
    return aValue;
  }

  /**
   * Check that the passed Array contains no <code>null</code> value. But the whole array can be
   * <code>null</code> or empty.
   *
   * @param <T>
   *        Type to be checked and returned
   * @param aValue
   *        The Array to check. May be <code>null</code>.
   * @param aName
   *        The name of the value (e.g. the parameter name)
   * @return The passed value. Maybe <code>null</code>.
   * @throws IllegalArgumentException
   *         if the passed value is not empty and a <code>null</code> value is contained
   */
  @Nullable
  public static <T> T [] noNullValue (final T @Nullable [] aValue, @NonNull final Supplier <? extends String> aName)
  {
    if (aValue != null && isEnabled ())
    {
      int nIndex = 0;
      for (final T aItem : aValue)
      {
        if (aItem == null)
          throw new IllegalArgumentException ("Item " + nIndex + " of array '" + aName.get () + "' may not be null!");
        ++nIndex;
      }
    }
    return aValue;
  }

  /**
   * Check that the passed iterable contains no <code>null</code> value. But the whole iterable can
   * be <code>null</code> or empty.
   *
   * @param <T>
   *        Type to be checked and returned
   * @param aValue
   *        The collection to check. May be <code>null</code>.
   * @param sName
   *        The name of the value (e.g. the parameter name)
   * @return The passed value. Maybe <code>null</code>.
   * @throws IllegalArgumentException
   *         if the passed value is not empty and a <code>null</code> value is contained
   */
  @Nullable
  public static <T extends Iterable <?>> T noNullValue (@Nullable final T aValue, @NonNull final String sName)
  {
    if (aValue != null && isEnabled ())
    {
      int nIndex = 0;
      for (final Object aItem : aValue)
      {
        if (aItem == null)
          throw new IllegalArgumentException ("Item " + nIndex + " of iterable '" + sName + "' may not be null!");
        ++nIndex;
      }
    }
    return aValue;
  }

  /**
   * Check that the passed iterable contains no <code>null</code> value. But the whole iterable can
   * be <code>null</code> or empty.
   *
   * @param <T>
   *        Type to be checked and returned
   * @param aValue
   *        The collection to check. May be <code>null</code>.
   * @param aName
   *        The name of the value (e.g. the parameter name)
   * @return The passed value. Maybe <code>null</code>.
   * @throws IllegalArgumentException
   *         if the passed value is not empty and a <code>null</code> value is contained
   */
  @Nullable
  public static <T extends Iterable <?>> T noNullValue (@Nullable final T aValue,
                                                        @NonNull final Supplier <? extends String> aName)
  {
    if (aValue != null && isEnabled ())
    {
      int nIndex = 0;
      for (final Object aItem : aValue)
      {
        if (aItem == null)
          throw new IllegalArgumentException ("Item " +
                                              nIndex +
                                              " of iterable '" +
                                              aName.get () +
                                              "' may not be null!");
        ++nIndex;
      }
    }
    return aValue;
  }

  /**
   * Check that the passed map contains no <code>null</code> key or value. But the whole map can be
   * <code>null</code> or empty.
   *
   * @param <T>
   *        Type to be checked and returned
   * @param aValue
   *        The map to check. May be <code>null</code>.
   * @param sName
   *        The name of the value (e.g. the parameter name)
   * @return The passed value. Maybe <code>null</code>.
   * @throws IllegalArgumentException
   *         if the passed value is not empty and a <code>null</code> key or <code>null</code> value
   *         is contained
   */
  @Nullable
  @CodingStyleguideUnaware
  public static <T extends Map <?, ?>> T noNullValue (@Nullable final T aValue, @NonNull final String sName)
  {
    if (aValue != null && isEnabled ())
    {
      for (final Map.Entry <?, ?> aEntry : aValue.entrySet ())
      {
        if (aEntry.getKey () == null)
          throw new IllegalArgumentException ("A key of map '" + sName + "' may not be null!");
        if (aEntry.getValue () == null)
          throw new IllegalArgumentException ("A value of map '" + sName + "' may not be null!");
      }
    }
    return aValue;
  }

  /**
   * Check that the passed map contains no <code>null</code> key or value. But the whole map can be
   * <code>null</code> or empty.
   *
   * @param <T>
   *        Type to be checked and returned
   * @param aValue
   *        The map to check. May be <code>null</code>.
   * @param aName
   *        The name of the value (e.g. the parameter name)
   * @return The passed value. Maybe <code>null</code>.
   * @throws IllegalArgumentException
   *         if the passed value is not empty and a <code>null</code> key or <code>null</code> value
   *         is contained
   */
  @Nullable
  @CodingStyleguideUnaware
  public static <T extends Map <?, ?>> T noNullValue (@Nullable final T aValue,
                                                      @NonNull final Supplier <? extends String> aName)
  {
    if (aValue != null && isEnabled ())
    {
      for (final Map.Entry <?, ?> aEntry : aValue.entrySet ())
      {
        if (aEntry.getKey () == null)
          throw new IllegalArgumentException ("A key of map '" + aName.get () + "' may not be null!");
        if (aEntry.getValue () == null)
          throw new IllegalArgumentException ("A value of map '" + aName.get () + "' may not be null!");
      }
    }
    return aValue;
  }

  /**
   * Check that the passed Array is not <code>null</code> and that no <code>null</code> value is
   * contained.
   *
   * @param <T>
   *        Type to be checked and returned
   * @param aValue
   *        The Array to check.
   * @param sName
   *        The name of the value (e.g. the parameter name)
   * @return The passed value.
   * @throws IllegalArgumentException
   *         if the passed value is null or a <code>null</code> value is contained
   */
  @NonNull
  public static <T> T [] notNullNoNullValue (@NonNull final T [] aValue, @NonNull final String sName)
  {
    notNull (aValue, sName);
    noNullValue (aValue, sName);
    return aValue;
  }

  /**
   * Check that the passed Array is not <code>null</code> and that no <code>null</code> value is
   * contained.
   *
   * @param <T>
   *        Type to be checked and returned
   * @param aValue
   *        The Array to check.
   * @param aName
   *        The name of the value (e.g. the parameter name)
   * @return The passed value.
   * @throws IllegalArgumentException
   *         if the passed value is null or a <code>null</code> value is contained
   */
  @NonNull
  public static <T> T [] notNullNoNullValue (@NonNull final T [] aValue,
                                             @NonNull final Supplier <? extends String> aName)
  {
    notNull (aValue, aName);
    noNullValue (aValue, aName);
    return aValue;
  }

  /**
   * Check that the passed collection is not <code>null</code> and that no <code>null</code> value
   * is contained.
   *
   * @param <T>
   *        Type to be checked and returned
   * @param aValue
   *        The collection to check.
   * @param sName
   *        The name of the value (e.g. the parameter name)
   * @return The passed value.
   * @throws IllegalArgumentException
   *         if the passed value is <code>null</code> or a <code>null</code> value is contained
   */
  @NonNull
  public static <T extends Iterable <?>> T notNullNoNullValue (@NonNull final T aValue, @NonNull final String sName)
  {
    notNull (aValue, sName);
    noNullValue (aValue, sName);
    return aValue;
  }

  /**
   * Check that the passed collection is not <code>null</code> and that no <code>null</code> value
   * is contained.
   *
   * @param <T>
   *        Type to be checked and returned
   * @param aValue
   *        The collection to check.
   * @param aName
   *        The name of the value (e.g. the parameter name)
   * @return The passed value.
   * @throws IllegalArgumentException
   *         if the passed value is <code>null</code> or a <code>null</code> value is contained
   */
  @NonNull
  public static <T extends Iterable <?>> T notNullNoNullValue (@NonNull final T aValue,
                                                               @NonNull final Supplier <? extends String> aName)
  {
    notNull (aValue, aName);
    noNullValue (aValue, aName);
    return aValue;
  }

  /**
   * Check that the passed map is not <code>null</code> and that no <code>null</code> value is
   * contained.
   *
   * @param <T>
   *        Type to be checked and returned
   * @param aValue
   *        The map to check.
   * @param sName
   *        The name of the value (e.g. the parameter name)
   * @return The passed value.
   * @throws IllegalArgumentException
   *         if the passed value is <code>null</code> or a <code>null</code> value is contained
   */
  @NonNull
  @CodingStyleguideUnaware
  public static <T extends Map <?, ?>> T notNullNoNullValue (@NonNull final T aValue, @NonNull final String sName)
  {
    notNull (aValue, sName);
    noNullValue (aValue, sName);
    return aValue;
  }

  /**
   * Check that the passed map is not <code>null</code> and that no <code>null</code> value is
   * contained.
   *
   * @param <T>
   *        Type to be checked and returned
   * @param aValue
   *        The map to check.
   * @param aName
   *        The name of the value (e.g. the parameter name)
   * @return The passed value.
   * @throws IllegalArgumentException
   *         if the passed value is <code>null</code> or a <code>null</code> value is contained
   */
  @NonNull
  @CodingStyleguideUnaware
  public static <T extends Map <?, ?>> T notNullNoNullValue (@NonNull final T aValue,
                                                             @NonNull final Supplier <? extends String> aName)
  {
    notNull (aValue, aName);
    noNullValue (aValue, aName);
    return aValue;
  }

  /**
   * Check that the passed Array is neither <code>null</code> nor empty and that no
   * <code>null</code> value is contained.
   *
   * @param <T>
   *        Type to be checked and returned
   * @param aValue
   *        The Array to check.
   * @param sName
   *        The name of the value (e.g. the parameter name)
   * @return The passed value.
   * @throws IllegalArgumentException
   *         if the passed value is empty or a <code>null</code> value is contained
   */
  @NonNull
  public static <T> T [] notEmptyNoNullValue (@NonNull final T [] aValue, @NonNull final String sName)
  {
    notEmpty (aValue, sName);
    noNullValue (aValue, sName);
    return aValue;
  }

  /**
   * Check that the passed Array is neither <code>null</code> nor empty and that no
   * <code>null</code> value is contained.
   *
   * @param <T>
   *        Type to be checked and returned
   * @param aValue
   *        The Array to check.
   * @param aName
   *        The name of the value (e.g. the parameter name)
   * @return The passed value.
   * @throws IllegalArgumentException
   *         if the passed value is empty or a <code>null</code> value is contained
   */
  @NonNull
  public static <T> T [] notEmptyNoNullValue (@NonNull final T [] aValue,
                                              @NonNull final Supplier <? extends String> aName)
  {
    notEmpty (aValue, aName);
    noNullValue (aValue, aName);
    return aValue;
  }

  /**
   * Check that the passed collection is neither <code>null</code> nor empty and that no
   * <code>null</code> value is contained.
   *
   * @param <T>
   *        Type to be checked and returned
   * @param aValue
   *        The collection to check.
   * @param sName
   *        The name of the value (e.g. the parameter name)
   * @return The passed value.
   * @throws IllegalArgumentException
   *         if the passed value is empty or a <code>null</code> value is contained
   */
  @NonNull
  public static <T extends Iterable <?>> T notEmptyNoNullValue (@NonNull final T aValue, @NonNull final String sName)
  {
    notEmpty (aValue, sName);
    noNullValue (aValue, sName);
    return aValue;
  }

  /**
   * Check that the passed collection is neither <code>null</code> nor empty and that no
   * <code>null</code> value is contained.
   *
   * @param <T>
   *        Type to be checked and returned
   * @param aValue
   *        The collection to check.
   * @param aName
   *        The name of the value (e.g. the parameter name)
   * @return The passed value.
   * @throws IllegalArgumentException
   *         if the passed value is empty or a <code>null</code> value is contained
   */
  @NonNull
  public static <T extends Iterable <?>> T notEmptyNoNullValue (@NonNull final T aValue,
                                                                @NonNull final Supplier <? extends String> aName)
  {
    notEmpty (aValue, aName);
    noNullValue (aValue, aName);
    return aValue;
  }

  /**
   * Check that the passed map is neither <code>null</code> nor empty and that no <code>null</code>
   * value is contained.
   *
   * @param <T>
   *        Type to be checked and returned
   * @param aValue
   *        The map to check.
   * @param sName
   *        The name of the value (e.g. the parameter name)
   * @return The passed value.
   * @throws IllegalArgumentException
   *         if the passed value is empty or a <code>null</code> value is contained
   */
  @NonNull
  @CodingStyleguideUnaware
  public static <T extends Map <?, ?>> T notEmptyNoNullValue (@NonNull final T aValue, @NonNull final String sName)
  {
    notEmpty (aValue, sName);
    noNullValue (aValue, sName);
    return aValue;
  }

  /**
   * Check that the passed map is neither <code>null</code> nor empty and that no <code>null</code>
   * value is contained.
   *
   * @param <T>
   *        Type to be checked and returned
   * @param aValue
   *        The map to check.
   * @param aName
   *        The name of the value (e.g. the parameter name)
   * @return The passed value.
   * @throws IllegalArgumentException
   *         if the passed value is empty or a <code>null</code> value is contained
   */
  @NonNull
  @CodingStyleguideUnaware
  public static <T extends Map <?, ?>> T notEmptyNoNullValue (@NonNull final T aValue,
                                                              @NonNull final Supplier <? extends String> aName)
  {
    notEmpty (aValue, aName);
    noNullValue (aValue, aName);
    return aValue;
  }

  /**
   * Check that the passed value is not <code>null</code> and not equal to the provided value.
   *
   * @param <T>
   *        Type to be checked and returned
   * @param aValue
   *        The value to check. May not be <code>null</code>.
   * @param sName
   *        The name of the value (e.g. the parameter name)
   * @param aUnexpectedValue
   *        The value that may not be equal to aValue. May not be <code>null</code>.
   * @return The passed value.
   * @throws NullPointerException
   *         if the passed value or the unexpected value is <code>null</code>.
   * @throws IllegalArgumentException
   *         if the passed value is equal to the unexpected value.
   */
  @NonNull
  public static <T> T notNullNotEquals (@NonNull final T aValue,
                                        @NonNull final String sName,
                                        @NonNull final T aUnexpectedValue)
  {
    if (isEnabled () && (aValue == null || aUnexpectedValue == null || aValue.equals (aUnexpectedValue)))
      return notNullNotEquals (aValue, () -> sName, aUnexpectedValue);
    return aValue;
  }

  /**
   * Check that the passed value is not <code>null</code> and not equal to the provided value.
   *
   * @param <T>
   *        Type to be checked and returned
   * @param aValue
   *        The value to check. May not be <code>null</code>.
   * @param aName
   *        The name of the value (e.g. the parameter name)
   * @param aUnexpectedValue
   *        The value that may not be equal to aValue. May not be <code>null</code>.
   * @return The passed value.
   * @throws NullPointerException
   *         if the passed value or the unexpected value is <code>null</code>.
   * @throws IllegalArgumentException
   *         if the passed value is equal to the unexpected value.
   */
  @NonNull
  public static <T> T notNullNotEquals (@NonNull final T aValue,
                                        @NonNull final Supplier <? extends String> aName,
                                        @NonNull final T aUnexpectedValue)
  {
    notNull (aValue, aName);
    notNull (aUnexpectedValue, "UnexpectedValue");
    if (isEnabled ())
      if (aValue.equals (aUnexpectedValue))
        throw new IllegalArgumentException ("The value of '" +
                                            aName.get () +
                                            "' may not be equal to " +
                                            aUnexpectedValue +
                                            "!");
    return aValue;
  }

  /**
   * Check that the passed value is not <code>null</code> and equal to the provided expected value.
   *
   * @param <T>
   *        Type to be checked and returned
   * @param aValue
   *        The value to check.
   * @param sName
   *        The name of the value (e.g. the parameter name)
   * @param aExpectedValue
   *        The expected value. May not be <code>null</code>.
   * @return The passed value.
   * @throws NullPointerException
   *         if the passed value is <code>null</code>.
   * @throws IllegalArgumentException
   *         if the passed value is not equal to the expected value.
   */
  @NonNull
  public static <T> T notNullAndEquals (@NonNull final T aValue,
                                        @NonNull final String sName,
                                        @NonNull final T aExpectedValue)
  {
    if (isEnabled () && (aValue == null || !aValue.equals (aExpectedValue)))
      return notNullAndEquals (aValue, () -> sName, aExpectedValue);
    return aValue;
  }

  /**
   * Check that the passed value is not <code>null</code> and equal to the provided expected value.
   *
   * @param <T>
   *        Type to be checked and returned
   * @param aValue
   *        The value to check.
   * @param aName
   *        The name of the value (e.g. the parameter name)
   * @param aExpectedValue
   *        The expected value. May not be <code>null</code>.
   * @return The passed value.
   * @throws NullPointerException
   *         if the passed value is <code>null</code>.
   * @throws IllegalArgumentException
   *         if the passed value is not equal to the expected value.
   */
  @NonNull
  public static <T> T notNullAndEquals (@NonNull final T aValue,
                                        @NonNull final Supplier <? extends String> aName,
                                        @NonNull final T aExpectedValue)
  {
    notNull (aValue, aName);
    if (isEnabled ())
      if (!aValue.equals (aExpectedValue))
        throw new IllegalArgumentException ("The value of '" +
                                            aName.get () +
                                            "' does not match the expected value. Passed value: " +
                                            aValue +
                                            " -- Expected value: " +
                                            aExpectedValue);
    return aValue;
  }

  /**
   * Check that the passed value is the same as the provided expected value using <code>==</code> to
   * check comparison.
   *
   * @param <T>
   *        Type to be checked and returned
   * @param aValue
   *        The value to check.
   * @param sName
   *        The name of the value (e.g. the parameter name)
   * @param aExpectedValue
   *        The expected value. May be <code>null</code>.
   * @return The passed value and maybe <code>null</code> if the expected value is null.
   * @throws IllegalArgumentException
   *         if the passed value is not the same as the expected value.
   */
  @Nullable
  public static <T> T isSame (@Nullable final T aValue, @NonNull final String sName, @Nullable final T aExpectedValue)
  {
    if (EqualsHelper.identityDifferent (aValue, aExpectedValue) && isEnabled ())
      return isSame (aValue, () -> sName, aExpectedValue);
    return aValue;
  }

  /**
   * Check that the passed value is the same as the provided expected value using <code>==</code> to
   * check comparison.
   *
   * @param <T>
   *        Type to be checked and returned
   * @param aValue
   *        The value to check.
   * @param aName
   *        The name of the value (e.g. the parameter name)
   * @param aExpectedValue
   *        The expected value. May be <code>null</code>.
   * @return The passed value and maybe <code>null</code> if the expected value is
   *         <code>null</code>.
   * @throws IllegalArgumentException
   *         if the passed value is not the same as the expected value.
   */
  @Nullable
  public static <T> T isSame (@Nullable final T aValue,
                              @NonNull final Supplier <? extends String> aName,
                              @Nullable final T aExpectedValue)
  {
    if (EqualsHelper.identityDifferent (aValue, aExpectedValue) && isEnabled ())
      throw new IllegalArgumentException ("The value of '" +
                                          aName.get () +
                                          "' does not match the expected value. Passed value: " +
                                          aValue +
                                          " -- Expected value: " +
                                          aExpectedValue);
    return aValue;
  }

  /**
   * Check that the passed value is the same as the provided expected value using
   * <code>equals</code> to check comparison.
   *
   * @param <T>
   *        Type to be checked and returned
   * @param aValue
   *        The value to check.
   * @param sName
   *        The name of the value (e.g. the parameter name)
   * @param aExpectedValue
   *        The expected value. May be <code>null</code>.
   * @return The passed value and maybe <code>null</code> if the expected value is null.
   * @throws IllegalArgumentException
   *         if the passed value is not equal to the expected value.
   */
  @Nullable
  public static <T> T isEqual (@Nullable final T aValue, @Nullable final T aExpectedValue, @NonNull final String sName)
  {
    if (isEnabled () && !EqualsHelper.equals (aValue, aExpectedValue))
      return isEqual (aValue, aExpectedValue, () -> sName);
    return aValue;
  }

  /**
   * Check that the passed value is the same as the provided expected value using
   * <code>equals</code> to check comparison.
   *
   * @param <T>
   *        Type to be checked and returned
   * @param aValue
   *        The value to check.
   * @param aName
   *        The name of the value (e.g. the parameter name)
   * @param aExpectedValue
   *        The expected value. May be <code>null</code>.
   * @return The passed value and maybe <code>null</code> if the expected value is null.
   * @throws IllegalArgumentException
   *         if the passed value is not equal to the expected value.
   */
  @Nullable
  public static <T> T isEqual (@Nullable final T aValue,
                               @Nullable final T aExpectedValue,
                               @NonNull final Supplier <? extends String> aName)
  {
    if (isEnabled ())
      if (!EqualsHelper.equals (aValue, aExpectedValue))
        throw new IllegalArgumentException ("The value of '" +
                                            aName.get () +
                                            "' does not match the expected value. Passed value: " +
                                            aValue +
                                            " -- Expected value: " +
                                            aExpectedValue);
    return aValue;
  }

  /**
   * Check that the passed value is the same as the provided expected value using <code>==</code> to
   * check comparison.
   *
   * @param nValue
   *        The First value.
   * @param nExpectedValue
   *        The expected value.
   * @param sName
   *        The name of the value (e.g. the parameter name)
   * @throws IllegalArgumentException
   *         if the passed value is not equal to the expected value.
   */
  public static void isEqual (final int nValue, final int nExpectedValue, @NonNull final String sName)
  {
    if (nValue != nExpectedValue && isEnabled ())
      isEqual (nValue, nExpectedValue, () -> sName);
  }

  /**
   * Check that the passed value is the same as the provided expected value using <code>==</code> to
   * check comparison.
   *
   * @param nValue
   *        The First value.
   * @param nExpectedValue
   *        The expected value.
   * @param aName
   *        The name of the value (e.g. the parameter name)
   * @throws IllegalArgumentException
   *         if the passed value is not equal to the expected value.
   */
  public static void isEqual (final int nValue,
                              final int nExpectedValue,
                              @NonNull final Supplier <? extends String> aName)
  {
    if (nValue != nExpectedValue && isEnabled ())
      throw new IllegalArgumentException ("The value of '" +
                                          aName.get () +
                                          "' does not match the expected value. Passed value: " +
                                          nValue +
                                          " -- Expected value: " +
                                          nExpectedValue);
  }

  /**
   * Check that the passed value is the same as the provided expected value using <code>==</code> to
   * check comparison.
   *
   * @param nValue
   *        The First value.
   * @param nExpectedValue
   *        The expected value.
   * @param sName
   *        The name of the value (e.g. the parameter name)
   * @throws IllegalArgumentException
   *         if the passed value is not equal to the expected value.
   */
  public static void isEqual (final long nValue, final long nExpectedValue, @NonNull final String sName)
  {
    if (nValue != nExpectedValue && isEnabled ())
      isEqual (nValue, nExpectedValue, () -> sName);
  }

  /**
   * Check that the passed value is the same as the provided expected value using <code>==</code> to
   * check comparison.
   *
   * @param nValue
   *        The First value.
   * @param nExpectedValue
   *        The expected value.
   * @param aName
   *        The name of the value (e.g. the parameter name)
   * @throws IllegalArgumentException
   *         if the passed value is not equal to the expected value.
   */
  public static void isEqual (final long nValue,
                              final long nExpectedValue,
                              @NonNull final Supplier <? extends String> aName)
  {
    if (nValue != nExpectedValue && isEnabled ())
      throw new IllegalArgumentException ("The value of '" +
                                          aName.get () +
                                          "' does not match the expected value. Passed value: " +
                                          nValue +
                                          " -- Expected value: " +
                                          nExpectedValue);
  }

  /**
   * Check that the passed value is the same as the provided expected value using <code>==</code> to
   * check comparison.
   *
   * @param dValue
   *        The First value.
   * @param dExpectedValue
   *        The expected value.
   * @param sName
   *        The name of the value (e.g. the parameter name)
   * @throws IllegalArgumentException
   *         if the passed value is not equal to the expected value.
   */
  public static void isEqual (final double dValue, final double dExpectedValue, @NonNull final String sName)
  {
    if (!EqualsHelper.equals (dValue, dExpectedValue) && isEnabled ())
      isEqual (dValue, dExpectedValue, () -> sName);
  }

  /**
   * Check that the passed value is the same as the provided expected value using <code>==</code> to
   * check comparison.
   *
   * @param dValue
   *        The First value.
   * @param dExpectedValue
   *        The expected value.
   * @param aName
   *        The name of the value (e.g. the parameter name)
   * @throws IllegalArgumentException
   *         if the passed value is not equal to the expected value.
   */
  public static void isEqual (final double dValue,
                              final double dExpectedValue,
                              @NonNull final Supplier <? extends String> aName)
  {
    if (!EqualsHelper.equals (dValue, dExpectedValue) && isEnabled ())
      throw new IllegalArgumentException ("The value of '" +
                                          aName.get () +
                                          "' does not match the expected value. Passed value: " +
                                          dValue +
                                          " -- Expected value: " +
                                          dExpectedValue);
  }

  /**
   * Check that the passed value is &ge; 0.
   *
   * @param nValue
   *        The value to check.
   * @param sName
   *        The name of the value (e.g. the parameter name)
   * @return The passed value.
   * @throws IllegalArgumentException
   *         if the passed value is &lt; 0.
   */
  public static int isGE0 (final int nValue, @NonNull final String sName)
  {
    if (nValue < 0 && isEnabled ())
      return isGE0 (nValue, () -> sName);
    return nValue;
  }

  /**
   * Check that the passed value is &ge; 0.
   *
   * @param nValue
   *        The value to check.
   * @param aName
   *        The name supplier of the value (e.g. the parameter name)
   * @return The passed value.
   * @throws IllegalArgumentException
   *         if the passed value is &lt; 0.
   */
  public static int isGE0 (final int nValue, @NonNull final Supplier <? extends String> aName)
  {
    if (nValue < 0 && isEnabled ())
      throw new IllegalArgumentException ("The value of '" +
                                          aName.get () +
                                          "' must be >= 0! The current value is: " +
                                          nValue);
    return nValue;
  }

  /**
   * Check that the passed value is &ge; 0.
   *
   * @param nValue
   *        The value to check.
   * @param sName
   *        The name of the value (e.g. the parameter name)
   * @return The passed value.
   * @throws IllegalArgumentException
   *         if the passed value is &lt; 0.
   */
  public static long isGE0 (final long nValue, @NonNull final String sName)
  {
    if (nValue < 0 && isEnabled ())
      return isGE0 (nValue, () -> sName);
    return nValue;
  }

  /**
   * Check that the passed value is &ge; 0.
   *
   * @param nValue
   *        The value to check.
   * @param aName
   *        The name supplier of the value (e.g. the parameter name)
   * @return The passed value.
   * @throws IllegalArgumentException
   *         if the passed value is &lt; 0.
   */
  public static long isGE0 (final long nValue, @NonNull final Supplier <? extends String> aName)
  {
    if (nValue < 0 && isEnabled ())
      throw new IllegalArgumentException ("The value of '" +
                                          aName.get () +
                                          "' must be >= 0! The current value is: " +
                                          nValue);
    return nValue;
  }

  /**
   * Check that the passed value is &ge; 0.
   *
   * @param nValue
   *        The value to check.
   * @param sName
   *        The name of the value (e.g. the parameter name)
   * @return The passed value.
   * @throws IllegalArgumentException
   *         if the passed value is &lt; 0.
   */
  public static short isGE0 (final short nValue, @NonNull final String sName)
  {
    if (nValue < 0 && isEnabled ())
      return isGE0 (nValue, () -> sName);
    return nValue;
  }

  /**
   * Check that the passed value is &ge; 0.
   *
   * @param nValue
   *        The value to check.
   * @param aName
   *        The name supplier of the value (e.g. the parameter name)
   * @return The passed value.
   * @throws IllegalArgumentException
   *         if the passed value is &lt; 0.
   */
  public static short isGE0 (final short nValue, @NonNull final Supplier <? extends String> aName)
  {
    if (nValue < 0 && isEnabled ())
      throw new IllegalArgumentException ("The value of '" +
                                          aName.get () +
                                          "' must be >= 0! The current value is: " +
                                          nValue);
    return nValue;
  }

  /**
   * Check that the passed value is &ge; 0.
   *
   * @param dValue
   *        The value to check.
   * @param sName
   *        The name of the value (e.g. the parameter name)
   * @return The passed value.
   * @throws IllegalArgumentException
   *         if the passed value is &lt; 0.
   */
  public static double isGE0 (final double dValue, @NonNull final String sName)
  {
    if (dValue < 0 && isEnabled ())
      return isGE0 (dValue, () -> sName);
    return dValue;
  }

  /**
   * Check that the passed value is &ge; 0.
   *
   * @param dValue
   *        The value to check.
   * @param aName
   *        The name supplier of the value (e.g. the parameter name)
   * @return The passed value.
   * @throws IllegalArgumentException
   *         if the passed value is &lt; 0.
   */
  public static double isGE0 (final double dValue, @NonNull final Supplier <? extends String> aName)
  {
    if (dValue < 0 && isEnabled ())
      throw new IllegalArgumentException ("The value of '" +
                                          aName.get () +
                                          "' must be >= 0! The current value is: " +
                                          dValue);
    return dValue;
  }

  /**
   * Check that the passed value is &ge; 0.
   *
   * @param fValue
   *        The value to check.
   * @param sName
   *        The name of the value (e.g. the parameter name)
   * @return The passed value.
   * @throws IllegalArgumentException
   *         if the passed value is &lt; 0.
   */
  public static float isGE0 (final float fValue, @NonNull final String sName)
  {
    if (fValue < 0 && isEnabled ())
      return isGE0 (fValue, () -> sName);
    return fValue;
  }

  /**
   * Check that the passed value is &ge; 0.
   *
   * @param fValue
   *        The value to check.
   * @param aName
   *        The name supplier of the value (e.g. the parameter name)
   * @return The passed value.
   * @throws IllegalArgumentException
   *         if the passed value is &lt; 0.
   */
  public static float isGE0 (final float fValue, @NonNull final Supplier <? extends String> aName)
  {
    if (fValue < 0 && isEnabled ())
      throw new IllegalArgumentException ("The value of '" +
                                          aName.get () +
                                          "' must be >= 0! The current value is: " +
                                          fValue);
    return fValue;
  }

  /**
   * Check that the passed value is &ge; 0.
   *
   * @param aValue
   *        The value to check. May not be <code>null</code>.
   * @param sName
   *        The name of the value (e.g. the parameter name)
   * @return The passed value.
   * @throws IllegalArgumentException
   *         if the passed value is &lt; 0.
   */
  @NonNull
  public static BigDecimal isGE0 (@NonNull final BigDecimal aValue, @NonNull final String sName)
  {
    if (isEnabled () && (aValue == null || aValue.compareTo (BigDecimal.ZERO) < 0))
      return isGE0 (aValue, () -> sName);
    return aValue;
  }

  /**
   * Check that the passed value is &ge; 0.
   *
   * @param aValue
   *        The value to check. May not be <code>null</code>.
   * @param aName
   *        The name supplier of the value (e.g. the parameter name)
   * @return The passed value.
   * @throws IllegalArgumentException
   *         if the passed value is &lt; 0.
   */
  @NonNull
  public static BigDecimal isGE0 (@NonNull final BigDecimal aValue, @NonNull final Supplier <? extends String> aName)
  {
    notNull (aValue, aName);
    if (isEnabled ())
      if (aValue.compareTo (BigDecimal.ZERO) < 0)
        throw new IllegalArgumentException ("The value of '" +
                                            aName.get () +
                                            "' must be >= 0! The current value is: " +
                                            aValue);
    return aValue;
  }

  /**
   * Check that the passed value is &ge; 0.
   *
   * @param aValue
   *        The value to check. May not be <code>null</code>.
   * @param sName
   *        The name of the value (e.g. the parameter name)
   * @return The passed value.
   * @throws IllegalArgumentException
   *         if the passed value is &lt; 0.
   */
  @NonNull
  public static BigInteger isGE0 (@NonNull final BigInteger aValue, @NonNull final String sName)
  {
    if (isEnabled () && (aValue == null || aValue.compareTo (BigInteger.ZERO) < 0))
      return isGE0 (aValue, () -> sName);
    return aValue;
  }

  /**
   * Check that the passed value is &ge; 0.
   *
   * @param aValue
   *        The value to check. May not be <code>null</code>.
   * @param aName
   *        The name supplier of the value (e.g. the parameter name)
   * @return The passed value.
   * @throws IllegalArgumentException
   *         if the passed value is &lt; 0.
   */
  @NonNull
  public static BigInteger isGE0 (@NonNull final BigInteger aValue, @NonNull final Supplier <? extends String> aName)
  {
    notNull (aValue, aName);
    if (isEnabled ())
      if (aValue.compareTo (BigInteger.ZERO) < 0)
        throw new IllegalArgumentException ("The value of '" +
                                            aName.get () +
                                            "' must be >= 0! The current value is: " +
                                            aValue);
    return aValue;
  }

  /**
   * Check that the passed value is &gt; 0.
   *
   * @param nValue
   *        The value to check.
   * @param sName
   *        The name of the value (e.g. the parameter name)
   * @return The passed value.
   * @throws IllegalArgumentException
   *         if the passed value is &le; 0.
   */
  public static int isGT0 (final int nValue, @NonNull final String sName)
  {
    if (nValue <= 0 && isEnabled ())
      return isGT0 (nValue, () -> sName);
    return nValue;
  }

  /**
   * Check that the passed value is &gt; 0.
   *
   * @param nValue
   *        The value to check.
   * @param aName
   *        The name supplier of the value (e.g. the parameter name)
   * @return The passed value.
   * @throws IllegalArgumentException
   *         if the passed value is &le; 0.
   */
  public static int isGT0 (final int nValue, @NonNull final Supplier <? extends String> aName)
  {
    if (nValue <= 0 && isEnabled ())
      throw new IllegalArgumentException ("The value of '" +
                                          aName.get () +
                                          "' must be > 0! The current value is: " +
                                          nValue);
    return nValue;
  }

  /**
   * Check that the passed value is &gt; 0.
   *
   * @param nValue
   *        The value to check.
   * @param sName
   *        The name of the value (e.g. the parameter name)
   * @return The passed value.
   * @throws IllegalArgumentException
   *         if the passed value is &le; 0.
   */
  public static long isGT0 (final long nValue, @NonNull final String sName)
  {
    if (nValue <= 0 && isEnabled ())
      return isGT0 (nValue, () -> sName);
    return nValue;
  }

  /**
   * Check that the passed value is &gt; 0.
   *
   * @param nValue
   *        The value to check.
   * @param aName
   *        The name supplier of the value (e.g. the parameter name)
   * @return The passed value.
   * @throws IllegalArgumentException
   *         if the passed value is &le; 0.
   */
  public static long isGT0 (final long nValue, @NonNull final Supplier <? extends String> aName)
  {
    if (nValue <= 0 && isEnabled ())
      throw new IllegalArgumentException ("The value of '" +
                                          aName.get () +
                                          "' must be > 0! The current value is: " +
                                          nValue);
    return nValue;
  }

  /**
   * Check that the passed value is &gt; 0.
   *
   * @param nValue
   *        The value to check.
   * @param sName
   *        The name of the value (e.g. the parameter name)
   * @return The passed value.
   * @throws IllegalArgumentException
   *         if the passed value is &le; 0.
   */
  public static short isGT0 (final short nValue, @NonNull final String sName)
  {
    if (nValue <= 0 && isEnabled ())
      return isGT0 (nValue, () -> sName);
    return nValue;
  }

  /**
   * Check that the passed value is &gt; 0.
   *
   * @param nValue
   *        The value to check.
   * @param aName
   *        The name supplier of the value (e.g. the parameter name)
   * @return The passed value.
   * @throws IllegalArgumentException
   *         if the passed value is &le; 0.
   */
  public static short isGT0 (final short nValue, @NonNull final Supplier <? extends String> aName)
  {
    if (nValue <= 0 && isEnabled ())
      throw new IllegalArgumentException ("The value of '" +
                                          aName.get () +
                                          "' must be > 0! The current value is: " +
                                          nValue);
    return nValue;
  }

  /**
   * Check that the passed value is &gt; 0.
   *
   * @param dValue
   *        The value to check.
   * @param sName
   *        The name of the value (e.g. the parameter name)
   * @return The passed value.
   * @throws IllegalArgumentException
   *         if the passed value is &le; 0.
   */
  public static double isGT0 (final double dValue, @NonNull final String sName)
  {
    if (dValue <= 0 && isEnabled ())
      return isGT0 (dValue, () -> sName);
    return dValue;
  }

  /**
   * Check that the passed value is &gt; 0.
   *
   * @param dValue
   *        The value to check.
   * @param aName
   *        The name supplier of the value (e.g. the parameter name)
   * @return The passed value.
   * @throws IllegalArgumentException
   *         if the passed value is &le; 0.
   */
  public static double isGT0 (final double dValue, @NonNull final Supplier <? extends String> aName)
  {
    if (dValue <= 0 && isEnabled ())
      throw new IllegalArgumentException ("The value of '" +
                                          aName.get () +
                                          "' must be > 0! The current value is: " +
                                          dValue);
    return dValue;
  }

  /**
   * Check that the passed value is &gt; 0.
   *
   * @param fValue
   *        The value to check.
   * @param sName
   *        The name of the value (e.g. the parameter name)
   * @return The passed value.
   * @throws IllegalArgumentException
   *         if the passed value is &le; 0.
   */
  public static float isGT0 (final float fValue, @NonNull final String sName)
  {
    if (fValue <= 0 && isEnabled ())
      return isGT0 (fValue, () -> sName);
    return fValue;
  }

  /**
   * Check that the passed value is &gt; 0.
   *
   * @param fValue
   *        The value to check.
   * @param aName
   *        The name supplier of the value (e.g. the parameter name)
   * @return The passed value.
   * @throws IllegalArgumentException
   *         if the passed value is &le; 0.
   */
  public static float isGT0 (final float fValue, @NonNull final Supplier <? extends String> aName)
  {
    if (fValue <= 0 && isEnabled ())
      throw new IllegalArgumentException ("The value of '" +
                                          aName.get () +
                                          "' must be > 0! The current value is: " +
                                          fValue);
    return fValue;
  }

  /**
   * Check that the passed value is &gt; 0.
   *
   * @param aValue
   *        The value to check. May not be <code>null</code>.
   * @param sName
   *        The name of the value (e.g. the parameter name)
   * @return The passed value.
   * @throws IllegalArgumentException
   *         if the passed value is &le; 0.
   */
  @NonNull
  public static BigDecimal isGT0 (@NonNull final BigDecimal aValue, @NonNull final String sName)
  {
    if (isEnabled () && (aValue == null || aValue.compareTo (BigDecimal.ZERO) <= 0))
      return isGT0 (aValue, () -> sName);
    return aValue;
  }

  /**
   * Check that the passed value is &gt; 0.
   *
   * @param aValue
   *        The value to check. May not be <code>null</code>.
   * @param aName
   *        The name supplier of the value (e.g. the parameter name)
   * @return The passed value.
   * @throws IllegalArgumentException
   *         if the passed value is &le; 0.
   */
  @NonNull
  public static BigDecimal isGT0 (@NonNull final BigDecimal aValue, @NonNull final Supplier <? extends String> aName)
  {
    notNull (aValue, aName);
    if (isEnabled ())
      if (aValue.compareTo (BigDecimal.ZERO) <= 0)
        throw new IllegalArgumentException ("The value of '" +
                                            aName.get () +
                                            "' must be > 0! The current value is: " +
                                            aValue);
    return aValue;
  }

  /**
   * Check that the passed value is &gt; 0.
   *
   * @param aValue
   *        The value to check. May not be <code>null</code>.
   * @param sName
   *        The name of the value (e.g. the parameter name)
   * @return The passed value.
   * @throws IllegalArgumentException
   *         if the passed value is &le; 0.
   */
  @NonNull
  public static BigInteger isGT0 (@NonNull final BigInteger aValue, @NonNull final String sName)
  {
    if (isEnabled () && (aValue == null || aValue.compareTo (BigInteger.ZERO) <= 0))
      return isGT0 (aValue, () -> sName);
    return aValue;
  }

  /**
   * Check that the passed value is &gt; 0.
   *
   * @param aValue
   *        The value to check. May not be <code>null</code>.
   * @param aName
   *        The name supplier of the value (e.g. the parameter name)
   * @return The passed value.
   * @throws IllegalArgumentException
   *         if the passed value is &le; 0.
   */
  @NonNull
  public static BigInteger isGT0 (@NonNull final BigInteger aValue, @NonNull final Supplier <? extends String> aName)
  {
    notNull (aValue, aName);
    if (isEnabled ())
      if (aValue.compareTo (BigInteger.ZERO) <= 0)
        throw new IllegalArgumentException ("The value of '" +
                                            aName.get () +
                                            "' must be > 0! The current value is: " +
                                            aValue);
    return aValue;
  }

  /**
   * Check that the passed value is not equal to 0.
   *
   * @param nValue
   *        The value to check.
   * @param sName
   *        The name of the value (e.g. the parameter name)
   * @return The passed value.
   * @throws IllegalArgumentException
   *         if the passed value is 0.
   */
  public static int isNE0 (final int nValue, @NonNull final String sName)
  {
    if (nValue == 0 && isEnabled ())
      return isNE0 (nValue, () -> sName);
    return nValue;
  }

  /**
   * Check that the passed value is not equal to 0.
   *
   * @param nValue
   *        The value to check.
   * @param aName
   *        The name supplier of the value (e.g. the parameter name)
   * @return The passed value.
   * @throws IllegalArgumentException
   *         if the passed value is 0.
   */
  public static int isNE0 (final int nValue, @NonNull final Supplier <? extends String> aName)
  {
    if (nValue == 0 && isEnabled ())
      throw new IllegalArgumentException ("The value of '" +
                                          aName.get () +
                                          "' must not be 0! The current value is: " +
                                          nValue);
    return nValue;
  }

  /**
   * Check that the passed value is not equal to 0.
   *
   * @param nValue
   *        The value to check.
   * @param sName
   *        The name of the value (e.g. the parameter name)
   * @return The passed value.
   * @throws IllegalArgumentException
   *         if the passed value is 0.
   */
  public static long isNE0 (final long nValue, @NonNull final String sName)
  {
    if (nValue == 0 && isEnabled ())
      return isNE0 (nValue, () -> sName);
    return nValue;
  }

  /**
   * Check that the passed value is not equal to 0.
   *
   * @param nValue
   *        The value to check.
   * @param aName
   *        The name supplier of the value (e.g. the parameter name)
   * @return The passed value.
   * @throws IllegalArgumentException
   *         if the passed value is 0.
   */
  public static long isNE0 (final long nValue, @NonNull final Supplier <? extends String> aName)
  {
    if (nValue == 0 && isEnabled ())
      throw new IllegalArgumentException ("The value of '" +
                                          aName.get () +
                                          "' must not be 0! The current value is: " +
                                          nValue);
    return nValue;
  }

  /**
   * Check that the passed value is not equal to 0.
   *
   * @param dValue
   *        The value to check.
   * @param sName
   *        The name of the value (e.g. the parameter name)
   * @return The passed value.
   * @throws IllegalArgumentException
   *         if the passed value is 0.
   */
  public static double isNE0 (final double dValue, @NonNull final String sName)
  {
    if (dValue == 0 && isEnabled ())
      return isNE0 (dValue, () -> sName);
    return dValue;
  }

  /**
   * Check that the passed value is not equal to 0.
   *
   * @param dValue
   *        The value to check.
   * @param aName
   *        The name supplier of the value (e.g. the parameter name)
   * @return The passed value.
   * @throws IllegalArgumentException
   *         if the passed value is 0.
   */
  public static double isNE0 (final double dValue, @NonNull final Supplier <? extends String> aName)
  {
    if (dValue == 0 && isEnabled ())
      throw new IllegalArgumentException ("The value of '" +
                                          aName.get () +
                                          "' must not be 0! The current value is: " +
                                          dValue);
    return dValue;
  }

  /**
   * Check that the passed value is not equal to 0.
   *
   * @param aValue
   *        The value to check. May not be <code>null</code>.
   * @param sName
   *        The name of the value (e.g. the parameter name)
   * @return The passed value.
   * @throws IllegalArgumentException
   *         if the passed value is 0.
   */
  @NonNull
  public static BigDecimal isNE0 (@NonNull final BigDecimal aValue, @NonNull final String sName)
  {
    if (isEnabled () && (aValue == null || aValue.compareTo (BigDecimal.ZERO) == 0))
      return isNE0 (aValue, () -> sName);
    return aValue;
  }

  /**
   * Check that the passed value is not equal to 0.
   *
   * @param aValue
   *        The value to check. May not be <code>null</code>.
   * @param aName
   *        The name supplier of the value (e.g. the parameter name)
   * @return The passed value.
   * @throws IllegalArgumentException
   *         if the passed value is 0.
   */
  @NonNull
  public static BigDecimal isNE0 (@NonNull final BigDecimal aValue, @NonNull final Supplier <? extends String> aName)
  {
    notNull (aValue, aName);
    if (isEnabled ())
      if (aValue.compareTo (BigDecimal.ZERO) == 0)
        throw new IllegalArgumentException ("The value of '" +
                                            aName.get () +
                                            "' must not be 0! The current value is: " +
                                            aValue);
    return aValue;
  }

  /**
   * Check that the passed value is not equal to 0.
   *
   * @param aValue
   *        The value to check. May not be <code>null</code>.
   * @param sName
   *        The name of the value (e.g. the parameter name)
   * @return The passed value.
   * @throws IllegalArgumentException
   *         if the passed value is 0.
   */
  @NonNull
  public static BigInteger isNE0 (@NonNull final BigInteger aValue, @NonNull final String sName)
  {
    if (isEnabled () && (aValue == null || aValue.compareTo (BigInteger.ZERO) == 0))
      return isNE0 (aValue, () -> sName);
    return aValue;
  }

  /**
   * Check that the passed value is not equal to 0.
   *
   * @param aValue
   *        The value to check. May not be <code>null</code>.
   * @param aName
   *        The name supplier of the value (e.g. the parameter name)
   * @return The passed value.
   * @throws IllegalArgumentException
   *         if the passed value is 0.
   */
  @NonNull
  public static BigInteger isNE0 (@NonNull final BigInteger aValue, @NonNull final Supplier <? extends String> aName)
  {
    notNull (aValue, aName);
    if (isEnabled ())
      if (aValue.compareTo (BigInteger.ZERO) == 0)
        throw new IllegalArgumentException ("The value of '" +
                                            aName.get () +
                                            "' must not be 0! The current value is: " +
                                            aValue);
    return aValue;
  }

  /**
   * Check that the passed value is &le; 0.
   *
   * @param nValue
   *        The value to check.
   * @param sName
   *        The name of the value (e.g. the parameter name)
   * @return The passed value.
   * @throws IllegalArgumentException
   *         if the passed value is &gt; 0.
   */
  public static int isLE0 (final int nValue, @NonNull final String sName)
  {
    if (nValue > 0 && isEnabled ())
      return isLE0 (nValue, () -> sName);
    return nValue;
  }

  /**
   * Check that the passed value is &le; 0.
   *
   * @param nValue
   *        The value to check.
   * @param aName
   *        The name supplier of the value (e.g. the parameter name)
   * @return The passed value.
   * @throws IllegalArgumentException
   *         if the passed value is &gt; 0.
   */
  public static int isLE0 (final int nValue, @NonNull final Supplier <? extends String> aName)
  {
    if (nValue > 0 && isEnabled ())
      throw new IllegalArgumentException ("The value of '" +
                                          aName.get () +
                                          "' must be <= 0! The current value is: " +
                                          nValue);
    return nValue;
  }

  /**
   * Check that the passed value is &le; 0.
   *
   * @param nValue
   *        The value to check.
   * @param sName
   *        The name of the value (e.g. the parameter name)
   * @return The passed value.
   * @throws IllegalArgumentException
   *         if the passed value is &gt; 0.
   */
  public static long isLE0 (final long nValue, @NonNull final String sName)
  {
    if (nValue > 0 && isEnabled ())
      return isLE0 (nValue, () -> sName);
    return nValue;
  }

  /**
   * Check that the passed value is &le; 0.
   *
   * @param nValue
   *        The value to check.
   * @param aName
   *        The name supplier of the value (e.g. the parameter name)
   * @return The passed value.
   * @throws IllegalArgumentException
   *         if the passed value is &gt; 0.
   */
  public static long isLE0 (final long nValue, @NonNull final Supplier <? extends String> aName)
  {
    if (nValue > 0 && isEnabled ())
      throw new IllegalArgumentException ("The value of '" +
                                          aName.get () +
                                          "' must be <= 0! The current value is: " +
                                          nValue);
    return nValue;
  }

  /**
   * Check that the passed value is &le; 0.
   *
   * @param nValue
   *        The value to check.
   * @param sName
   *        The name of the value (e.g. the parameter name)
   * @return The passed value.
   * @throws IllegalArgumentException
   *         if the passed value is &gt; 0.
   */
  public static short isLE0 (final short nValue, @NonNull final String sName)
  {
    if (nValue > 0 && isEnabled ())
      return isLE0 (nValue, () -> sName);
    return nValue;
  }

  /**
   * Check that the passed value is &le; 0.
   *
   * @param nValue
   *        The value to check.
   * @param aName
   *        The name supplier of the value (e.g. the parameter name)
   * @return The passed value.
   * @throws IllegalArgumentException
   *         if the passed value is &gt; 0.
   */
  public static short isLE0 (final short nValue, @NonNull final Supplier <? extends String> aName)
  {
    if (nValue > 0 && isEnabled ())
      throw new IllegalArgumentException ("The value of '" +
                                          aName.get () +
                                          "' must be <= 0! The current value is: " +
                                          nValue);
    return nValue;
  }

  /**
   * Check that the passed value is &le; 0.
   *
   * @param dValue
   *        The value to check.
   * @param sName
   *        The name of the value (e.g. the parameter name)
   * @return The passed value.
   * @throws IllegalArgumentException
   *         if the passed value is &gt; 0.
   */
  public static double isLE0 (final double dValue, @NonNull final String sName)
  {
    if (dValue > 0 && isEnabled ())
      return isLE0 (dValue, () -> sName);
    return dValue;
  }

  /**
   * Check that the passed value is &le; 0.
   *
   * @param dValue
   *        The value to check.
   * @param aName
   *        The name supplier of the value (e.g. the parameter name)
   * @return The passed value.
   * @throws IllegalArgumentException
   *         if the passed value is &gt; 0.
   */
  public static double isLE0 (final double dValue, @NonNull final Supplier <? extends String> aName)
  {
    if (dValue > 0 && isEnabled ())
      throw new IllegalArgumentException ("The value of '" +
                                          aName.get () +
                                          "' must be <= 0! The current value is: " +
                                          dValue);
    return dValue;
  }

  /**
   * Check that the passed value is &le; 0.
   *
   * @param fValue
   *        The value to check.
   * @param sName
   *        The name of the value (e.g. the parameter name)
   * @return The passed value.
   * @throws IllegalArgumentException
   *         if the passed value is &gt; 0.
   */
  public static float isLE0 (final float fValue, @NonNull final String sName)
  {
    if (fValue > 0 && isEnabled ())
      return isLE0 (fValue, () -> sName);
    return fValue;
  }

  /**
   * Check that the passed value is &le; 0.
   *
   * @param fValue
   *        The value to check.
   * @param aName
   *        The name supplier of the value (e.g. the parameter name)
   * @return The passed value.
   * @throws IllegalArgumentException
   *         if the passed value is &gt; 0.
   */
  public static float isLE0 (final float fValue, @NonNull final Supplier <? extends String> aName)
  {
    if (fValue > 0 && isEnabled ())
      throw new IllegalArgumentException ("The value of '" +
                                          aName.get () +
                                          "' must be <= 0! The current value is: " +
                                          fValue);
    return fValue;
  }

  /**
   * Check that the passed value is &le; 0.
   *
   * @param aValue
   *        The value to check. May not be <code>null</code>.
   * @param sName
   *        The name of the value (e.g. the parameter name)
   * @return The passed value.
   * @throws IllegalArgumentException
   *         if the passed value is &gt; 0.
   */
  @NonNull
  public static BigDecimal isLE0 (@NonNull final BigDecimal aValue, @NonNull final String sName)
  {
    if (isEnabled () && (aValue == null || aValue.compareTo (BigDecimal.ZERO) > 0))
      return isLE0 (aValue, () -> sName);
    return aValue;
  }

  /**
   * Check that the passed value is &le; 0.
   *
   * @param aValue
   *        The value to check. May not be <code>null</code>.
   * @param aName
   *        The name supplier of the value (e.g. the parameter name)
   * @return The passed value.
   * @throws IllegalArgumentException
   *         if the passed value is &gt; 0.
   */
  @NonNull
  public static BigDecimal isLE0 (@NonNull final BigDecimal aValue, @NonNull final Supplier <? extends String> aName)
  {
    notNull (aValue, aName);
    if (isEnabled ())
      if (aValue.compareTo (BigDecimal.ZERO) > 0)
        throw new IllegalArgumentException ("The value of '" +
                                            aName.get () +
                                            "' must be <= 0! The current value is: " +
                                            aValue);
    return aValue;
  }

  /**
   * Check that the passed value is &le; 0.
   *
   * @param aValue
   *        The value to check. May not be <code>null</code>.
   * @param sName
   *        The name of the value (e.g. the parameter name)
   * @return The passed value.
   * @throws IllegalArgumentException
   *         if the passed value is &gt; 0.
   */
  @NonNull
  public static BigInteger isLE0 (@NonNull final BigInteger aValue, @NonNull final String sName)
  {
    if (isEnabled () && (aValue == null || aValue.compareTo (BigInteger.ZERO) > 0))
      return isLE0 (aValue, () -> sName);
    return aValue;
  }

  /**
   * Check that the passed value is &le; 0.
   *
   * @param aValue
   *        The value to check. May not be <code>null</code>.
   * @param aName
   *        The name supplier of the value (e.g. the parameter name)
   * @return The passed value.
   * @throws IllegalArgumentException
   *         if the passed value is &gt; 0.
   */
  @NonNull
  public static BigInteger isLE0 (@NonNull final BigInteger aValue, @NonNull final Supplier <? extends String> aName)
  {
    notNull (aValue, aName);
    if (isEnabled ())
      if (aValue.compareTo (BigInteger.ZERO) > 0)
        throw new IllegalArgumentException ("The value of '" +
                                            aName.get () +
                                            "' must be <= 0! The current value is: " +
                                            aValue);
    return aValue;
  }

  /**
   * Check that the passed value is &lt; 0.
   *
   * @param nValue
   *        The value to check.
   * @param sName
   *        The name of the value (e.g. the parameter name)
   * @return The passed value.
   * @throws IllegalArgumentException
   *         if the passed value is &ge; 0.
   */
  public static int isLT0 (final int nValue, @NonNull final String sName)
  {
    if (nValue >= 0 && isEnabled ())
      return isLT0 (nValue, () -> sName);
    return nValue;
  }

  /**
   * Check that the passed value is &lt; 0.
   *
   * @param nValue
   *        The value to check.
   * @param aName
   *        The name supplier of the value (e.g. the parameter name)
   * @return The passed value.
   * @throws IllegalArgumentException
   *         if the passed value is &ge; 0.
   */
  public static int isLT0 (final int nValue, @NonNull final Supplier <? extends String> aName)
  {
    if (nValue >= 0 && isEnabled ())
      throw new IllegalArgumentException ("The value of '" +
                                          aName.get () +
                                          "' must be < 0! The current value is: " +
                                          nValue);
    return nValue;
  }

  /**
   * Check that the passed value is &lt; 0.
   *
   * @param nValue
   *        The value to check.
   * @param sName
   *        The name of the value (e.g. the parameter name)
   * @return The passed value.
   * @throws IllegalArgumentException
   *         if the passed value is &ge; 0.
   */
  public static long isLT0 (final long nValue, @NonNull final String sName)
  {
    if (nValue >= 0 && isEnabled ())
      return isLT0 (nValue, () -> sName);
    return nValue;
  }

  /**
   * Check that the passed value is &lt; 0.
   *
   * @param nValue
   *        The value to check.
   * @param aName
   *        The name supplier of the value (e.g. the parameter name)
   * @return The passed value.
   * @throws IllegalArgumentException
   *         if the passed value is &ge; 0.
   */
  public static long isLT0 (final long nValue, @NonNull final Supplier <? extends String> aName)
  {
    if (nValue >= 0 && isEnabled ())
      throw new IllegalArgumentException ("The value of '" +
                                          aName.get () +
                                          "' must be < 0! The current value is: " +
                                          nValue);
    return nValue;
  }

  /**
   * Check that the passed value is &lt; 0.
   *
   * @param nValue
   *        The value to check.
   * @param sName
   *        The name of the value (e.g. the parameter name)
   * @return The passed value.
   * @throws IllegalArgumentException
   *         if the passed value is &ge; 0.
   */
  public static short isLT0 (final short nValue, @NonNull final String sName)
  {
    if (nValue >= 0 && isEnabled ())
      return isLT0 (nValue, () -> sName);
    return nValue;
  }

  /**
   * Check that the passed value is &lt; 0.
   *
   * @param nValue
   *        The value to check.
   * @param aName
   *        The name supplier of the value (e.g. the parameter name)
   * @return The passed value.
   * @throws IllegalArgumentException
   *         if the passed value is &ge; 0.
   */
  public static short isLT0 (final short nValue, @NonNull final Supplier <? extends String> aName)
  {
    if (nValue >= 0 && isEnabled ())
      throw new IllegalArgumentException ("The value of '" +
                                          aName.get () +
                                          "' must be < 0! The current value is: " +
                                          nValue);
    return nValue;
  }

  /**
   * Check that the passed value is &lt; 0.
   *
   * @param dValue
   *        The value to check.
   * @param sName
   *        The name of the value (e.g. the parameter name)
   * @return The passed value.
   * @throws IllegalArgumentException
   *         if the passed value is &ge; 0.
   */
  public static double isLT0 (final double dValue, @NonNull final String sName)
  {
    if (dValue >= 0 && isEnabled ())
      return isLT0 (dValue, () -> sName);
    return dValue;
  }

  /**
   * Check that the passed value is &lt; 0.
   *
   * @param dValue
   *        The value to check.
   * @param aName
   *        The name supplier of the value (e.g. the parameter name)
   * @return The passed value.
   * @throws IllegalArgumentException
   *         if the passed value is &ge; 0.
   */
  public static double isLT0 (final double dValue, @NonNull final Supplier <? extends String> aName)
  {
    if (dValue >= 0 && isEnabled ())
      throw new IllegalArgumentException ("The value of '" +
                                          aName.get () +
                                          "' must be < 0! The current value is: " +
                                          dValue);
    return dValue;
  }

  /**
   * Check that the passed value is &lt; 0.
   *
   * @param fValue
   *        The value to check.
   * @param sName
   *        The name of the value (e.g. the parameter name)
   * @return The passed value.
   * @throws IllegalArgumentException
   *         if the passed value is &ge; 0.
   */
  public static float isLT0 (final float fValue, @NonNull final String sName)
  {
    if (fValue >= 0 && isEnabled ())
      return isLT0 (fValue, () -> sName);
    return fValue;
  }

  /**
   * Check that the passed value is &lt; 0.
   *
   * @param fValue
   *        The value to check.
   * @param aName
   *        The name supplier of the value (e.g. the parameter name)
   * @return The passed value.
   * @throws IllegalArgumentException
   *         if the passed value is &ge; 0.
   */
  public static float isLT0 (final float fValue, @NonNull final Supplier <? extends String> aName)
  {
    if (fValue >= 0 && isEnabled ())
      throw new IllegalArgumentException ("The value of '" +
                                          aName.get () +
                                          "' must be < 0! The current value is: " +
                                          fValue);
    return fValue;
  }

  /**
   * Check that the passed value is &lt; 0.
   *
   * @param aValue
   *        The value to check. May not be <code>null</code>.
   * @param sName
   *        The name of the value (e.g. the parameter name)
   * @return The passed value.
   * @throws IllegalArgumentException
   *         if the passed value is &ge; 0.
   */
  @NonNull
  public static BigDecimal isLT0 (@NonNull final BigDecimal aValue, @NonNull final String sName)
  {
    if (isEnabled () && (aValue == null || aValue.compareTo (BigDecimal.ZERO) >= 0))
      return isLT0 (aValue, () -> sName);
    return aValue;
  }

  /**
   * Check that the passed value is &lt; 0.
   *
   * @param aValue
   *        The value to check. May not be <code>null</code>.
   * @param aName
   *        The name supplier of the value (e.g. the parameter name)
   * @return The passed value.
   * @throws IllegalArgumentException
   *         if the passed value is &ge; 0.
   */
  @NonNull
  public static BigDecimal isLT0 (@NonNull final BigDecimal aValue, @NonNull final Supplier <? extends String> aName)
  {
    notNull (aValue, aName);
    if (isEnabled ())
      if (aValue.compareTo (BigDecimal.ZERO) >= 0)
        throw new IllegalArgumentException ("The value of '" +
                                            aName.get () +
                                            "' must be < 0! The current value is: " +
                                            aValue);
    return aValue;
  }

  /**
   * Check that the passed value is &lt; 0.
   *
   * @param aValue
   *        The value to check. May not be <code>null</code>.
   * @param sName
   *        The name of the value (e.g. the parameter name)
   * @return The passed value.
   * @throws IllegalArgumentException
   *         if the passed value is &ge; 0.
   */
  @NonNull
  public static BigInteger isLT0 (@NonNull final BigInteger aValue, @NonNull final String sName)
  {
    if (isEnabled () && (aValue == null || aValue.compareTo (BigInteger.ZERO) >= 0))
      return isLT0 (aValue, () -> sName);
    return aValue;
  }

  /**
   * Check that the passed value is &lt; 0.
   *
   * @param aValue
   *        The value to check. May not be <code>null</code>.
   * @param aName
   *        The name supplier of the value (e.g. the parameter name)
   * @return The passed value.
   * @throws IllegalArgumentException
   *         if the passed value is &ge; 0.
   */
  @NonNull
  public static BigInteger isLT0 (@NonNull final BigInteger aValue, @NonNull final Supplier <? extends String> aName)
  {
    notNull (aValue, aName);
    if (isEnabled ())
      if (aValue.compareTo (BigInteger.ZERO) >= 0)
        throw new IllegalArgumentException ("The value of '" +
                                            aName.get () +
                                            "' must be < 0! The current value is: " +
                                            aValue);
    return aValue;
  }

  /**
   * Check if
   * <code>nValue &ge; nLowerBoundInclusive &amp;&amp; nValue &le; nUpperBoundInclusive</code>
   *
   * @param nValue
   *        Value
   * @param sName
   *        Name
   * @param nLowerBoundInclusive
   *        Lower bound
   * @param nUpperBoundInclusive
   *        Upper bound
   * @return The value
   */
  public static int isBetweenInclusive (final int nValue,
                                        @NonNull final String sName,
                                        final int nLowerBoundInclusive,
                                        final int nUpperBoundInclusive)
  {
    if ((nValue < nLowerBoundInclusive || nValue > nUpperBoundInclusive) && isEnabled ())
      return isBetweenInclusive (nValue, () -> sName, nLowerBoundInclusive, nUpperBoundInclusive);
    return nValue;
  }

  /**
   * Check if
   * <code>nValue &ge; nLowerBoundInclusive &amp;&amp; nValue &le; nUpperBoundInclusive</code>
   *
   * @param nValue
   *        Value
   * @param aName
   *        Name
   * @param nLowerBoundInclusive
   *        Lower bound
   * @param nUpperBoundInclusive
   *        Upper bound
   * @return The value
   */
  public static int isBetweenInclusive (final int nValue,
                                        @NonNull final Supplier <? extends String> aName,
                                        final int nLowerBoundInclusive,
                                        final int nUpperBoundInclusive)
  {
    if ((nValue < nLowerBoundInclusive || nValue > nUpperBoundInclusive) && isEnabled ())
      throw new IllegalArgumentException ("The value of '" +
                                          aName.get () +
                                          "' must be >= " +
                                          nLowerBoundInclusive +
                                          " and <= " +
                                          nUpperBoundInclusive +
                                          "! The current value is: " +
                                          nValue);
    return nValue;
  }

  /**
   * Check if
   * <code>nValue &ge; nLowerBoundInclusive &amp;&amp; nValue &le; nUpperBoundInclusive</code>
   *
   * @param nValue
   *        Value
   * @param sName
   *        Name
   * @param nLowerBoundInclusive
   *        Lower bound
   * @param nUpperBoundInclusive
   *        Upper bound
   * @return The value
   */
  public static long isBetweenInclusive (final long nValue,
                                         @NonNull final String sName,
                                         final long nLowerBoundInclusive,
                                         final long nUpperBoundInclusive)
  {
    if ((nValue < nLowerBoundInclusive || nValue > nUpperBoundInclusive) && isEnabled ())
      return isBetweenInclusive (nValue, () -> sName, nLowerBoundInclusive, nUpperBoundInclusive);
    return nValue;
  }

  /**
   * Check if
   * <code>nValue &ge; nLowerBoundInclusive &amp;&amp; nValue &le; nUpperBoundInclusive</code>
   *
   * @param nValue
   *        Value
   * @param aName
   *        Name
   * @param nLowerBoundInclusive
   *        Lower bound
   * @param nUpperBoundInclusive
   *        Upper bound
   * @return The value
   */
  public static long isBetweenInclusive (final long nValue,
                                         @NonNull final Supplier <? extends String> aName,
                                         final long nLowerBoundInclusive,
                                         final long nUpperBoundInclusive)
  {
    if ((nValue < nLowerBoundInclusive || nValue > nUpperBoundInclusive) && isEnabled ())
      throw new IllegalArgumentException ("The value of '" +
                                          aName.get () +
                                          "' must be >= " +
                                          nLowerBoundInclusive +
                                          " and <= " +
                                          nUpperBoundInclusive +
                                          "! The current value is: " +
                                          nValue);
    return nValue;
  }

  /**
   * Check if
   * <code>nValue &ge; nLowerBoundInclusive &amp;&amp; nValue &le; nUpperBoundInclusive</code>
   *
   * @param nValue
   *        Value
   * @param sName
   *        Name
   * @param nLowerBoundInclusive
   *        Lower bound
   * @param nUpperBoundInclusive
   *        Upper bound
   * @return The value
   */
  public static short isBetweenInclusive (final short nValue,
                                          @NonNull final String sName,
                                          final short nLowerBoundInclusive,
                                          final short nUpperBoundInclusive)
  {
    if ((nValue < nLowerBoundInclusive || nValue > nUpperBoundInclusive) && isEnabled ())
      return isBetweenInclusive (nValue, () -> sName, nLowerBoundInclusive, nUpperBoundInclusive);
    return nValue;
  }

  /**
   * Check if
   * <code>nValue &ge; nLowerBoundInclusive &amp;&amp; nValue &le; nUpperBoundInclusive</code>
   *
   * @param nValue
   *        Value
   * @param aName
   *        Name
   * @param nLowerBoundInclusive
   *        Lower bound
   * @param nUpperBoundInclusive
   *        Upper bound
   * @return The value
   */
  public static short isBetweenInclusive (final short nValue,
                                          @NonNull final Supplier <? extends String> aName,
                                          final short nLowerBoundInclusive,
                                          final short nUpperBoundInclusive)
  {
    if ((nValue < nLowerBoundInclusive || nValue > nUpperBoundInclusive) && isEnabled ())
      throw new IllegalArgumentException ("The value of '" +
                                          aName.get () +
                                          "' must be >= " +
                                          nLowerBoundInclusive +
                                          " and <= " +
                                          nUpperBoundInclusive +
                                          "! The current value is: " +
                                          nValue);
    return nValue;
  }

  /**
   * Check if
   * <code>nValue &ge; nLowerBoundInclusive &amp;&amp; nValue &le; nUpperBoundInclusive</code>
   *
   * @param dValue
   *        Value
   * @param sName
   *        Name
   * @param dLowerBoundInclusive
   *        Lower bound
   * @param dUpperBoundInclusive
   *        Upper bound
   * @return The value
   */
  public static double isBetweenInclusive (final double dValue,
                                           @NonNull final String sName,
                                           final double dLowerBoundInclusive,
                                           final double dUpperBoundInclusive)
  {
    if ((dValue < dLowerBoundInclusive || dValue > dUpperBoundInclusive) && isEnabled ())
      return isBetweenInclusive (dValue, () -> sName, dLowerBoundInclusive, dUpperBoundInclusive);
    return dValue;
  }

  /**
   * Check if
   * <code>nValue &ge; nLowerBoundInclusive &amp;&amp; nValue &le; nUpperBoundInclusive</code>
   *
   * @param dValue
   *        Value
   * @param aName
   *        Name
   * @param dLowerBoundInclusive
   *        Lower bound
   * @param dUpperBoundInclusive
   *        Upper bound
   * @return The value
   */
  public static double isBetweenInclusive (final double dValue,
                                           @NonNull final Supplier <? extends String> aName,
                                           final double dLowerBoundInclusive,
                                           final double dUpperBoundInclusive)
  {
    if ((dValue < dLowerBoundInclusive || dValue > dUpperBoundInclusive) && isEnabled ())
      throw new IllegalArgumentException ("The value of '" +
                                          aName.get () +
                                          "' must be >= " +
                                          dLowerBoundInclusive +
                                          " and <= " +
                                          dUpperBoundInclusive +
                                          "! The current value is: " +
                                          dValue);
    return dValue;
  }

  /**
   * Check if
   * <code>nValue &ge; nLowerBoundInclusive &amp;&amp; nValue &le; nUpperBoundInclusive</code>
   *
   * @param fValue
   *        Value
   * @param sName
   *        Name
   * @param fLowerBoundInclusive
   *        Lower bound
   * @param fUpperBoundInclusive
   *        Upper bound
   * @return The value
   */
  public static float isBetweenInclusive (final float fValue,
                                          @NonNull final String sName,
                                          final float fLowerBoundInclusive,
                                          final float fUpperBoundInclusive)
  {
    if ((fValue < fLowerBoundInclusive || fValue > fUpperBoundInclusive) && isEnabled ())
      return isBetweenInclusive (fValue, () -> sName, fLowerBoundInclusive, fUpperBoundInclusive);
    return fValue;
  }

  /**
   * Check if
   * <code>nValue &ge; nLowerBoundInclusive &amp;&amp; nValue &le; nUpperBoundInclusive</code>
   *
   * @param fValue
   *        Value
   * @param aName
   *        Name
   * @param fLowerBoundInclusive
   *        Lower bound
   * @param fUpperBoundInclusive
   *        Upper bound
   * @return The value
   */
  public static float isBetweenInclusive (final float fValue,
                                          @NonNull final Supplier <? extends String> aName,
                                          final float fLowerBoundInclusive,
                                          final float fUpperBoundInclusive)
  {
    if ((fValue < fLowerBoundInclusive || fValue > fUpperBoundInclusive) && isEnabled ())
      throw new IllegalArgumentException ("The value of '" +
                                          aName.get () +
                                          "' must be >= " +
                                          fLowerBoundInclusive +
                                          " and <= " +
                                          fUpperBoundInclusive +
                                          "! The current value is: " +
                                          fValue);
    return fValue;
  }

  /**
   * Check if
   * <code>nValue &ge; nLowerBoundInclusive &amp;&amp; nValue &le; nUpperBoundInclusive</code>
   *
   * @param aValue
   *        Value
   * @param sName
   *        Name
   * @param aLowerBoundInclusive
   *        Lower bound
   * @param aUpperBoundInclusive
   *        Upper bound
   * @return The value
   */
  @NonNull
  public static BigDecimal isBetweenInclusive (@NonNull final BigDecimal aValue,
                                               @NonNull final String sName,
                                               @NonNull final BigDecimal aLowerBoundInclusive,
                                               @NonNull final BigDecimal aUpperBoundInclusive)
  {
    if (isEnabled () &&
        (aValue == null ||
         aLowerBoundInclusive == null ||
         aUpperBoundInclusive == null ||
         aValue.compareTo (aLowerBoundInclusive) < 0 ||
         aValue.compareTo (aUpperBoundInclusive) > 0))
      return isBetweenInclusive (aValue, () -> sName, aLowerBoundInclusive, aUpperBoundInclusive);
    return aValue;
  }

  /**
   * Check if
   * <code>nValue &ge; nLowerBoundInclusive &amp;&amp; nValue &le; nUpperBoundInclusive</code>
   *
   * @param aValue
   *        Value
   * @param aName
   *        Name
   * @param aLowerBoundInclusive
   *        Lower bound
   * @param aUpperBoundInclusive
   *        Upper bound
   * @return The value
   */
  @NonNull
  public static BigDecimal isBetweenInclusive (@NonNull final BigDecimal aValue,
                                               @NonNull final Supplier <? extends String> aName,
                                               @NonNull final BigDecimal aLowerBoundInclusive,
                                               @NonNull final BigDecimal aUpperBoundInclusive)
  {
    notNull (aValue, aName);
    notNull (aLowerBoundInclusive, "LowerBoundInclusive");
    notNull (aUpperBoundInclusive, "UpperBoundInclusive");
    if (isEnabled ())
      if (aValue.compareTo (aLowerBoundInclusive) < 0 || aValue.compareTo (aUpperBoundInclusive) > 0)
        throw new IllegalArgumentException ("The value of '" +
                                            aName.get () +
                                            "' must be >= " +
                                            aLowerBoundInclusive +
                                            " and <= " +
                                            aUpperBoundInclusive +
                                            "! The current value is: " +
                                            aValue);
    return aValue;
  }

  /**
   * Check if
   * <code>nValue &ge; nLowerBoundInclusive &amp;&amp; nValue &le; nUpperBoundInclusive</code>
   *
   * @param aValue
   *        Value
   * @param sName
   *        Name
   * @param aLowerBoundInclusive
   *        Lower bound
   * @param aUpperBoundInclusive
   *        Upper bound
   * @return The value
   */
  @NonNull
  public static BigInteger isBetweenInclusive (@NonNull final BigInteger aValue,
                                               @NonNull final String sName,
                                               @NonNull final BigInteger aLowerBoundInclusive,
                                               @NonNull final BigInteger aUpperBoundInclusive)
  {
    if (isEnabled () &&
        (aValue == null ||
         aLowerBoundInclusive == null ||
         aUpperBoundInclusive == null ||
         aValue.compareTo (aLowerBoundInclusive) < 0 ||
         aValue.compareTo (aUpperBoundInclusive) > 0))
      return isBetweenInclusive (aValue, () -> sName, aLowerBoundInclusive, aUpperBoundInclusive);
    return aValue;
  }

  /**
   * Check if
   * <code>nValue &ge; nLowerBoundInclusive &amp;&amp; nValue &le; nUpperBoundInclusive</code>
   *
   * @param aValue
   *        Value
   * @param aName
   *        Name
   * @param aLowerBoundInclusive
   *        Lower bound
   * @param aUpperBoundInclusive
   *        Upper bound
   * @return The value
   */
  @NonNull
  public static BigInteger isBetweenInclusive (@NonNull final BigInteger aValue,
                                               @NonNull final Supplier <? extends String> aName,
                                               @NonNull final BigInteger aLowerBoundInclusive,
                                               @NonNull final BigInteger aUpperBoundInclusive)
  {
    notNull (aValue, aName);
    notNull (aLowerBoundInclusive, "LowerBoundInclusive");
    notNull (aUpperBoundInclusive, "UpperBoundInclusive");
    if (isEnabled ())
      if (aValue.compareTo (aLowerBoundInclusive) < 0 || aValue.compareTo (aUpperBoundInclusive) > 0)
        throw new IllegalArgumentException ("The value of '" +
                                            aName.get () +
                                            "' must be >= " +
                                            aLowerBoundInclusive +
                                            " and <= " +
                                            aUpperBoundInclusive +
                                            "! The current value is: " +
                                            aValue);
    return aValue;
  }

  /**
   * Check if
   * <code>nValue &gt; nLowerBoundInclusive &amp;&amp; nValue &lt; nUpperBoundInclusive</code>
   *
   * @param nValue
   *        Value
   * @param sName
   *        Name
   * @param nLowerBoundExclusive
   *        Lower bound
   * @param nUpperBoundExclusive
   *        Upper bound
   * @return The value
   */
  public static int isBetweenExclusive (final int nValue,
                                        @NonNull final String sName,
                                        final int nLowerBoundExclusive,
                                        final int nUpperBoundExclusive)
  {
    if ((nValue <= nLowerBoundExclusive || nValue >= nUpperBoundExclusive) && isEnabled ())
      return isBetweenExclusive (nValue, () -> sName, nLowerBoundExclusive, nUpperBoundExclusive);
    return nValue;
  }

  /**
   * Check if
   * <code>nValue &gt; nLowerBoundInclusive &amp;&amp; nValue &lt; nUpperBoundInclusive</code>
   *
   * @param nValue
   *        Value
   * @param aName
   *        Name
   * @param nLowerBoundExclusive
   *        Lower bound
   * @param nUpperBoundExclusive
   *        Upper bound
   * @return The value
   */
  public static int isBetweenExclusive (final int nValue,
                                        @NonNull final Supplier <? extends String> aName,
                                        final int nLowerBoundExclusive,
                                        final int nUpperBoundExclusive)
  {
    if ((nValue <= nLowerBoundExclusive || nValue >= nUpperBoundExclusive) && isEnabled ())
      throw new IllegalArgumentException ("The value of '" +
                                          aName.get () +
                                          "' must be > " +
                                          nLowerBoundExclusive +
                                          " and < " +
                                          nUpperBoundExclusive +
                                          "! The current value is: " +
                                          nValue);
    return nValue;
  }

  /**
   * Check if
   * <code>nValue &gt; nLowerBoundInclusive &amp;&amp; nValue &lt; nUpperBoundInclusive</code>
   *
   * @param nValue
   *        Value
   * @param sName
   *        Name
   * @param nLowerBoundExclusive
   *        Lower bound
   * @param nUpperBoundExclusive
   *        Upper bound
   * @return The value
   */
  public static long isBetweenExclusive (final long nValue,
                                         @NonNull final String sName,
                                         final long nLowerBoundExclusive,
                                         final long nUpperBoundExclusive)
  {
    if ((nValue <= nLowerBoundExclusive || nValue >= nUpperBoundExclusive) && isEnabled ())
      return isBetweenExclusive (nValue, () -> sName, nLowerBoundExclusive, nUpperBoundExclusive);
    return nValue;
  }

  /**
   * Check if
   * <code>nValue &gt; nLowerBoundInclusive &amp;&amp; nValue &lt; nUpperBoundInclusive</code>
   *
   * @param nValue
   *        Value
   * @param aName
   *        Name
   * @param nLowerBoundExclusive
   *        Lower bound
   * @param nUpperBoundExclusive
   *        Upper bound
   * @return The value
   */
  public static long isBetweenExclusive (final long nValue,
                                         @NonNull final Supplier <? extends String> aName,
                                         final long nLowerBoundExclusive,
                                         final long nUpperBoundExclusive)
  {
    if ((nValue <= nLowerBoundExclusive || nValue >= nUpperBoundExclusive) && isEnabled ())
      throw new IllegalArgumentException ("The value of '" +
                                          aName.get () +
                                          "' must be > " +
                                          nLowerBoundExclusive +
                                          " and < " +
                                          nUpperBoundExclusive +
                                          "! The current value is: " +
                                          nValue);
    return nValue;
  }

  /**
   * Check if
   * <code>nValue &gt; nLowerBoundInclusive &amp;&amp; nValue &lt; nUpperBoundInclusive</code>
   *
   * @param nValue
   *        Value
   * @param sName
   *        Name
   * @param nLowerBoundExclusive
   *        Lower bound
   * @param nUpperBoundExclusive
   *        Upper bound
   * @return The value
   */
  public static short isBetweenExclusive (final short nValue,
                                          @NonNull final String sName,
                                          final short nLowerBoundExclusive,
                                          final short nUpperBoundExclusive)
  {
    if ((nValue <= nLowerBoundExclusive || nValue >= nUpperBoundExclusive) && isEnabled ())
      return isBetweenExclusive (nValue, () -> sName, nLowerBoundExclusive, nUpperBoundExclusive);
    return nValue;
  }

  /**
   * Check if
   * <code>nValue &gt; nLowerBoundInclusive &amp;&amp; nValue &lt; nUpperBoundInclusive</code>
   *
   * @param nValue
   *        Value
   * @param aName
   *        Name
   * @param nLowerBoundExclusive
   *        Lower bound
   * @param nUpperBoundExclusive
   *        Upper bound
   * @return The value
   */
  public static short isBetweenExclusive (final short nValue,
                                          @NonNull final Supplier <? extends String> aName,
                                          final short nLowerBoundExclusive,
                                          final short nUpperBoundExclusive)
  {
    if ((nValue <= nLowerBoundExclusive || nValue >= nUpperBoundExclusive) && isEnabled ())
      throw new IllegalArgumentException ("The value of '" +
                                          aName.get () +
                                          "' must be > " +
                                          nLowerBoundExclusive +
                                          " and < " +
                                          nUpperBoundExclusive +
                                          "! The current value is: " +
                                          nValue);
    return nValue;
  }

  /**
   * Check if
   * <code>nValue &gt; nLowerBoundInclusive &amp;&amp; nValue &lt; nUpperBoundInclusive</code>
   *
   * @param dValue
   *        Value
   * @param sName
   *        Name
   * @param dLowerBoundExclusive
   *        Lower bound
   * @param dUpperBoundExclusive
   *        Upper bound
   * @return The value
   */
  public static double isBetweenExclusive (final double dValue,
                                           @NonNull final String sName,
                                           final double dLowerBoundExclusive,
                                           final double dUpperBoundExclusive)
  {
    if ((dValue <= dLowerBoundExclusive || dValue >= dUpperBoundExclusive) && isEnabled ())
      return isBetweenExclusive (dValue, () -> sName, dLowerBoundExclusive, dUpperBoundExclusive);
    return dValue;
  }

  /**
   * Check if
   * <code>nValue &gt; nLowerBoundInclusive &amp;&amp; nValue &lt; nUpperBoundInclusive</code>
   *
   * @param dValue
   *        Value
   * @param aName
   *        Name
   * @param dLowerBoundExclusive
   *        Lower bound
   * @param dUpperBoundExclusive
   *        Upper bound
   * @return The value
   */
  public static double isBetweenExclusive (final double dValue,
                                           @NonNull final Supplier <? extends String> aName,
                                           final double dLowerBoundExclusive,
                                           final double dUpperBoundExclusive)
  {
    if ((dValue <= dLowerBoundExclusive || dValue >= dUpperBoundExclusive) && isEnabled ())
      throw new IllegalArgumentException ("The value of '" +
                                          aName.get () +
                                          "' must be > " +
                                          dLowerBoundExclusive +
                                          " and < " +
                                          dUpperBoundExclusive +
                                          "! The current value is: " +
                                          dValue);
    return dValue;
  }

  /**
   * Check if
   * <code>nValue &gt; nLowerBoundInclusive &amp;&amp; nValue &lt; nUpperBoundInclusive</code>
   *
   * @param fValue
   *        Value
   * @param sName
   *        Name
   * @param fLowerBoundExclusive
   *        Lower bound
   * @param fUpperBoundExclusive
   *        Upper bound
   * @return The value
   */
  public static float isBetweenExclusive (final float fValue,
                                          @NonNull final String sName,
                                          final float fLowerBoundExclusive,
                                          final float fUpperBoundExclusive)
  {
    if ((fValue <= fLowerBoundExclusive || fValue >= fUpperBoundExclusive) && isEnabled ())
      return isBetweenExclusive (fValue, () -> sName, fLowerBoundExclusive, fUpperBoundExclusive);
    return fValue;
  }

  /**
   * Check if
   * <code>nValue &gt; nLowerBoundInclusive &amp;&amp; nValue &lt; nUpperBoundInclusive</code>
   *
   * @param fValue
   *        Value
   * @param aName
   *        Name
   * @param fLowerBoundExclusive
   *        Lower bound
   * @param fUpperBoundExclusive
   *        Upper bound
   * @return The value
   */
  public static float isBetweenExclusive (final float fValue,
                                          @NonNull final Supplier <? extends String> aName,
                                          final float fLowerBoundExclusive,
                                          final float fUpperBoundExclusive)
  {
    if ((fValue <= fLowerBoundExclusive || fValue >= fUpperBoundExclusive) && isEnabled ())
      throw new IllegalArgumentException ("The value of '" +
                                          aName.get () +
                                          "' must be > " +
                                          fLowerBoundExclusive +
                                          " and < " +
                                          fUpperBoundExclusive +
                                          "! The current value is: " +
                                          fValue);
    return fValue;
  }

  /**
   * Check if
   * <code>nValue &gt; nLowerBoundInclusive &amp;&amp; nValue &lt; nUpperBoundInclusive</code>
   *
   * @param aValue
   *        Value
   * @param sName
   *        Name
   * @param aLowerBoundExclusive
   *        Lower bound
   * @param aUpperBoundExclusive
   *        Upper bound
   * @return The value
   */
  @NonNull
  public static BigDecimal isBetweenExclusive (@NonNull final BigDecimal aValue,
                                               @NonNull final String sName,
                                               @NonNull final BigDecimal aLowerBoundExclusive,
                                               @NonNull final BigDecimal aUpperBoundExclusive)
  {
    if (isEnabled () &&
        (aValue == null ||
         aLowerBoundExclusive == null ||
         aUpperBoundExclusive == null ||
         aValue.compareTo (aLowerBoundExclusive) <= 0 ||
         aValue.compareTo (aUpperBoundExclusive) >= 0))
      return isBetweenExclusive (aValue, () -> sName, aLowerBoundExclusive, aUpperBoundExclusive);
    return aValue;
  }

  /**
   * Check if
   * <code>nValue &gt; nLowerBoundInclusive &amp;&amp; nValue &lt; nUpperBoundInclusive</code>
   *
   * @param aValue
   *        Value
   * @param aName
   *        Name
   * @param aLowerBoundExclusive
   *        Lower bound
   * @param aUpperBoundExclusive
   *        Upper bound
   * @return The value
   */
  @NonNull
  public static BigDecimal isBetweenExclusive (@NonNull final BigDecimal aValue,
                                               @NonNull final Supplier <? extends String> aName,
                                               @NonNull final BigDecimal aLowerBoundExclusive,
                                               @NonNull final BigDecimal aUpperBoundExclusive)
  {
    notNull (aValue, aName);
    notNull (aLowerBoundExclusive, "LowerBoundInclusive");
    notNull (aUpperBoundExclusive, "UpperBoundInclusive");
    if (isEnabled ())
      if (aValue.compareTo (aLowerBoundExclusive) <= 0 || aValue.compareTo (aUpperBoundExclusive) >= 0)
        throw new IllegalArgumentException ("The value of '" +
                                            aName.get () +
                                            "' must be > " +
                                            aLowerBoundExclusive +
                                            " and < " +
                                            aUpperBoundExclusive +
                                            "! The current value is: " +
                                            aValue);
    return aValue;
  }

  /**
   * Check if
   * <code>nValue &gt; nLowerBoundInclusive &amp;&amp; nValue &lt; nUpperBoundInclusive</code>
   *
   * @param aValue
   *        Value
   * @param sName
   *        Name
   * @param aLowerBoundExclusive
   *        Lower bound
   * @param aUpperBoundExclusive
   *        Upper bound
   * @return The value
   */
  @NonNull
  public static BigInteger isBetweenExclusive (@NonNull final BigInteger aValue,
                                               @NonNull final String sName,
                                               @NonNull final BigInteger aLowerBoundExclusive,
                                               @NonNull final BigInteger aUpperBoundExclusive)
  {
    if (isEnabled () &&
        (aValue == null ||
         aLowerBoundExclusive == null ||
         aUpperBoundExclusive == null ||
         aValue.compareTo (aLowerBoundExclusive) <= 0 ||
         aValue.compareTo (aUpperBoundExclusive) >= 0))
      return isBetweenExclusive (aValue, () -> sName, aLowerBoundExclusive, aUpperBoundExclusive);
    return aValue;
  }

  /**
   * Check if
   * <code>nValue &gt; nLowerBoundInclusive &amp;&amp; nValue &lt; nUpperBoundInclusive</code>
   *
   * @param aValue
   *        Value
   * @param aName
   *        Name
   * @param aLowerBoundExclusive
   *        Lower bound
   * @param aUpperBoundExclusive
   *        Upper bound
   * @return The value
   */
  @NonNull
  public static BigInteger isBetweenExclusive (@NonNull final BigInteger aValue,
                                               @NonNull final Supplier <? extends String> aName,
                                               @NonNull final BigInteger aLowerBoundExclusive,
                                               @NonNull final BigInteger aUpperBoundExclusive)
  {
    notNull (aValue, aName);
    notNull (aLowerBoundExclusive, "LowerBoundInclusive");
    notNull (aUpperBoundExclusive, "UpperBoundInclusive");
    if (isEnabled ())
      if (aValue.compareTo (aLowerBoundExclusive) <= 0 || aValue.compareTo (aUpperBoundExclusive) >= 0)
        throw new IllegalArgumentException ("The value of '" +
                                            aName.get () +
                                            "' must be > " +
                                            aLowerBoundExclusive +
                                            " and < " +
                                            aUpperBoundExclusive +
                                            "! The current value is: " +
                                            aValue);
    return aValue;
  }

  private static void _isArrayOfsLen (@Nonnegative final int nArrayLen,
                                      @Nonnegative final int nOfs,
                                      @Nonnegative final int nLen)
  {
    isGE0 (nOfs, "Offset");
    isGE0 (nLen, "Length");
    if (nOfs > nArrayLen - nLen && isEnabled ())
      throw new IllegalArgumentException ("Offset (" +
                                          nOfs +
                                          ") + length (" +
                                          nLen +
                                          ") exceeds array length (" +
                                          nArrayLen +
                                          ")");
  }

  /**
   * Check that the offset and length are valid for the passed array.
   *
   * @param aArray
   *        The array to check. May not be <code>null</code>.
   * @param nOfs
   *        The offset to check. Must be &ge; 0.
   * @param nLen
   *        The length to check. Must be &ge; 0.
   * @throws IllegalArgumentException
   *         if offset + length exceeds the array length.
   */
  public static void isArrayOfsLen (@NonNull final Object [] aArray,
                                    @Nonnegative final int nOfs,
                                    @Nonnegative final int nLen)
  {
    notNull (aArray, "Array");
    _isArrayOfsLen (aArray.length, nOfs, nLen);
  }

  /**
   * Check that the offset and length are valid for the passed boolean array.
   *
   * @param aArray
   *        The array to check. May not be <code>null</code>.
   * @param nOfs
   *        The offset to check. Must be &ge; 0.
   * @param nLen
   *        The length to check. Must be &ge; 0.
   * @throws IllegalArgumentException
   *         if offset + length exceeds the array length.
   */
  public static void isArrayOfsLen (final boolean @NonNull [] aArray,
                                    @Nonnegative final int nOfs,
                                    @Nonnegative final int nLen)
  {
    notNull (aArray, "Array");
    _isArrayOfsLen (aArray.length, nOfs, nLen);
  }

  /**
   * Check that the offset and length are valid for the passed byte array.
   *
   * @param aArray
   *        The array to check. May not be <code>null</code>.
   * @param nOfs
   *        The offset to check. Must be &ge; 0.
   * @param nLen
   *        The length to check. Must be &ge; 0.
   * @throws IllegalArgumentException
   *         if offset + length exceeds the array length.
   */
  public static void isArrayOfsLen (final byte @NonNull [] aArray,
                                    @Nonnegative final int nOfs,
                                    @Nonnegative final int nLen)
  {
    notNull (aArray, "Array");
    _isArrayOfsLen (aArray.length, nOfs, nLen);
  }

  /**
   * Check that the offset and length are valid for the passed char array.
   *
   * @param aArray
   *        The array to check. May not be <code>null</code>.
   * @param nOfs
   *        The offset to check. Must be &ge; 0.
   * @param nLen
   *        The length to check. Must be &ge; 0.
   * @throws IllegalArgumentException
   *         if offset + length exceeds the array length.
   */
  public static void isArrayOfsLen (final char @NonNull [] aArray,
                                    @Nonnegative final int nOfs,
                                    @Nonnegative final int nLen)
  {
    notNull (aArray, "Array");
    _isArrayOfsLen (aArray.length, nOfs, nLen);
  }

  /**
   * Check that the offset and length are valid for the passed double array.
   *
   * @param aArray
   *        The array to check. May not be <code>null</code>.
   * @param nOfs
   *        The offset to check. Must be &ge; 0.
   * @param nLen
   *        The length to check. Must be &ge; 0.
   * @throws IllegalArgumentException
   *         if offset + length exceeds the array length.
   */
  public static void isArrayOfsLen (final double @NonNull [] aArray,
                                    @Nonnegative final int nOfs,
                                    @Nonnegative final int nLen)
  {
    notNull (aArray, "Array");
    _isArrayOfsLen (aArray.length, nOfs, nLen);
  }

  /**
   * Check that the offset and length are valid for the passed float array.
   *
   * @param aArray
   *        The array to check. May not be <code>null</code>.
   * @param nOfs
   *        The offset to check. Must be &ge; 0.
   * @param nLen
   *        The length to check. Must be &ge; 0.
   * @throws IllegalArgumentException
   *         if offset + length exceeds the array length.
   */
  public static void isArrayOfsLen (final float @NonNull [] aArray,
                                    @Nonnegative final int nOfs,
                                    @Nonnegative final int nLen)
  {
    notNull (aArray, "Array");
    _isArrayOfsLen (aArray.length, nOfs, nLen);
  }

  /**
   * Check that the offset and length are valid for the passed int array.
   *
   * @param aArray
   *        The array to check. May not be <code>null</code>.
   * @param nOfs
   *        The offset to check. Must be &ge; 0.
   * @param nLen
   *        The length to check. Must be &ge; 0.
   * @throws IllegalArgumentException
   *         if offset + length exceeds the array length.
   */
  public static void isArrayOfsLen (final int @NonNull [] aArray,
                                    @Nonnegative final int nOfs,
                                    @Nonnegative final int nLen)
  {
    notNull (aArray, "Array");
    _isArrayOfsLen (aArray.length, nOfs, nLen);
  }

  /**
   * Check that the offset and length are valid for the passed long array.
   *
   * @param aArray
   *        The array to check. May not be <code>null</code>.
   * @param nOfs
   *        The offset to check. Must be &ge; 0.
   * @param nLen
   *        The length to check. Must be &ge; 0.
   * @throws IllegalArgumentException
   *         if offset + length exceeds the array length.
   */
  public static void isArrayOfsLen (final long @NonNull [] aArray,
                                    @Nonnegative final int nOfs,
                                    @Nonnegative final int nLen)
  {
    notNull (aArray, "Array");
    _isArrayOfsLen (aArray.length, nOfs, nLen);
  }

  /**
   * Check that the offset and length are valid for the passed short array.
   *
   * @param aArray
   *        The array to check. May not be <code>null</code>.
   * @param nOfs
   *        The offset to check. Must be &ge; 0.
   * @param nLen
   *        The length to check. Must be &ge; 0.
   * @throws IllegalArgumentException
   *         if offset + length exceeds the array length.
   */
  public static void isArrayOfsLen (final short @NonNull [] aArray,
                                    @Nonnegative final int nOfs,
                                    @Nonnegative final int nLen)
  {
    notNull (aArray, "Array");
    _isArrayOfsLen (aArray.length, nOfs, nLen);
  }
}
