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
package com.helger.base.tostring;

import java.util.Arrays;
import java.util.function.BooleanSupplier;
import java.util.function.DoublePredicate;
import java.util.function.IntPredicate;
import java.util.function.LongPredicate;
import java.util.function.Predicate;

import org.jspecify.annotations.NonNull;
import org.jspecify.annotations.Nullable;

import com.helger.annotation.concurrent.NotThreadSafe;
import com.helger.annotation.style.UsedInGeneratedCode;
import com.helger.base.equals.EqualsHelper;
import com.helger.base.functional.IBooleanPredicate;
import com.helger.base.functional.ICharPredicate;
import com.helger.base.string.StringHex;

/**
 * This is a utility class for easier <code>toString</code> method creations. It assumes that the
 * <code>toString</code> method is only used for the representation of the internal state and not
 * for creating human readable formats.
 * <p>
 * A real world example for a final class derived from {@link Object} or a base class looks like
 * this:
 * </p>
 *
 * <pre>
 * &#064;Override
 * public String toString ()
 * {
 *   return new ToStringGenerator (this).append (&quot;member1&quot;, member1).append (&quot;member2&quot;, member2).toString ();
 * }
 * </pre>
 * <p>
 * For a derived class, the typical code looks like this, assuming that the base class also used the
 * {@link ToStringGenerator}:
 * </p>
 *
 * <pre>
 * &#064;Override
 * public String toString ()
 * {
 *   return ToStringGenerator.getDerived (super.toString ())
 *                           .append (&quot;member3&quot;, member3)
 *                           .append (&quot;member4&quot;, member4)
 *                           .toString ();
 * }
 * </pre>
 *
 * @author Philip Helger
 */
@NotThreadSafe
@UsedInGeneratedCode
public final class ToStringGenerator
{
  /** String to be emitted for <code>null</code> values */
  public static final String CONSTANT_NULL = "null";
  /** String to be emitted for <code>this</code> values */
  public static final String CONSTANT_THIS = "this";
  /** String to be emitted for password values */
  public static final String CONSTANT_PASSWORD = "****";

  private static final int FIRST_FIELD = 1;
  private static final int APPENDED_CLOSING_BRACKET = 2;

  private final StringBuilder m_aSB = new StringBuilder ("[");
  private final Object m_aSrc;
  private int m_nIndex = 0;

  /**
   * Constructor.
   *
   * @param aSrc
   *        The source object for which the toString representation is to be generated. May be
   *        <code>null</code>.
   */
  public ToStringGenerator (@Nullable final Object aSrc)
  {
    if (aSrc != null)
    {
      final String sClassName = aSrc.getClass ().getName ();
      final int nIndex = sClassName.lastIndexOf ('.');
      m_aSB.append (nIndex == -1 ? sClassName : sClassName.substring (nIndex + 1))
           .append ("@0x")
           .append (StringHex.getHexStringLeadingZero (System.identityHashCode (aSrc), 8));
    }
    m_aSrc = aSrc;
  }

  private void _beforeAddField ()
  {
    if ((m_nIndex & FIRST_FIELD) == 0)
    {
      m_nIndex |= FIRST_FIELD;

      // Only if a valid source object was provided
      if (m_aSB.length () > 1)
        m_aSB.append (": ");
    }
    else
      m_aSB.append ("; ");
  }

  @NonNull
  private ToStringGenerator _appendSuper (final String sSuper)
  {
    _beforeAddField ();
    m_aSB.append (sSuper);
    return this;
  }

  /**
   * Append a boolean field.
   *
   * @param sField
   *        The name of the field. May not be <code>null</code>.
   * @param bValue
   *        The boolean value.
   * @return this for chaining
   */
  @NonNull
  public ToStringGenerator append (@NonNull final String sField, final boolean bValue)
  {
    _beforeAddField ();
    m_aSB.append (sField).append ('=').append (bValue);
    return this;
  }

  /**
   * Append a boolean array field.
   *
   * @param sField
   *        The name of the field. May not be <code>null</code>.
   * @param aValue
   *        The boolean array value. May be <code>null</code>.
   * @return this for chaining
   */
  @NonNull
  public ToStringGenerator append (@NonNull final String sField, final boolean @Nullable [] aValue)
  {
    _beforeAddField ();
    m_aSB.append (sField).append ('=').append (Arrays.toString (aValue));
    return this;
  }

  /**
   * Append a byte field.
   *
   * @param sField
   *        The name of the field. May not be <code>null</code>.
   * @param nValue
   *        The byte value.
   * @return this for chaining
   */
  @NonNull
  public ToStringGenerator append (@NonNull final String sField, final byte nValue)
  {
    _beforeAddField ();
    m_aSB.append (sField).append ('=').append (nValue);
    return this;
  }

  /**
   * Append a byte array field.
   *
   * @param sField
   *        The name of the field. May not be <code>null</code>.
   * @param aValue
   *        The byte array value. May be <code>null</code>.
   * @return this for chaining
   */
  @NonNull
  public ToStringGenerator append (@NonNull final String sField, final byte @Nullable [] aValue)
  {
    _beforeAddField ();
    m_aSB.append (sField).append ('=').append (Arrays.toString (aValue));
    return this;
  }

  /**
   * Append a char field.
   *
   * @param sField
   *        The name of the field. May not be <code>null</code>.
   * @param cValue
   *        The char value.
   * @return this for chaining
   */
  @NonNull
  public ToStringGenerator append (@NonNull final String sField, final char cValue)
  {
    _beforeAddField ();
    m_aSB.append (sField).append ('=').append ('\'').append (cValue).append ('\'');
    return this;
  }

  /**
   * Append a char array field.
   *
   * @param sField
   *        The name of the field. May not be <code>null</code>.
   * @param aValue
   *        The char array value. May be <code>null</code>.
   * @return this for chaining
   */
  @NonNull
  public ToStringGenerator append (@NonNull final String sField, final char @Nullable [] aValue)
  {
    _beforeAddField ();
    m_aSB.append (sField).append ('=').append (Arrays.toString (aValue));
    return this;
  }

  /**
   * Append a double field.
   *
   * @param sField
   *        The name of the field. May not be <code>null</code>.
   * @param dValue
   *        The double value.
   * @return this for chaining
   */
  @NonNull
  public ToStringGenerator append (@NonNull final String sField, final double dValue)
  {
    _beforeAddField ();
    m_aSB.append (sField).append ('=').append (dValue);
    return this;
  }

  /**
   * Append a double array field.
   *
   * @param sField
   *        The name of the field. May not be <code>null</code>.
   * @param aValue
   *        The double array value. May be <code>null</code>.
   * @return this for chaining
   */
  @NonNull
  public ToStringGenerator append (@NonNull final String sField, final double @Nullable [] aValue)
  {
    _beforeAddField ();
    m_aSB.append (sField).append ('=').append (Arrays.toString (aValue));
    return this;
  }

  /**
   * Append a float field.
   *
   * @param sField
   *        The name of the field. May not be <code>null</code>.
   * @param fValue
   *        The float value.
   * @return this for chaining
   */
  @NonNull
  public ToStringGenerator append (@NonNull final String sField, final float fValue)
  {
    _beforeAddField ();
    m_aSB.append (sField).append ('=').append (fValue);
    return this;
  }

  /**
   * Append a float array field.
   *
   * @param sField
   *        The name of the field. May not be <code>null</code>.
   * @param aValue
   *        The float array value. May be <code>null</code>.
   * @return this for chaining
   */
  @NonNull
  public ToStringGenerator append (@NonNull final String sField, final float @Nullable [] aValue)
  {
    _beforeAddField ();
    m_aSB.append (sField).append ('=').append (Arrays.toString (aValue));
    return this;
  }

  /**
   * Append an int field.
   *
   * @param sField
   *        The name of the field. May not be <code>null</code>.
   * @param nValue
   *        The int value.
   * @return this for chaining
   */
  @NonNull
  public ToStringGenerator append (@NonNull final String sField, final int nValue)
  {
    _beforeAddField ();
    m_aSB.append (sField).append ('=').append (nValue);
    return this;
  }

  /**
   * Append an int array field.
   *
   * @param sField
   *        The name of the field. May not be <code>null</code>.
   * @param aValue
   *        The int array value. May be <code>null</code>.
   * @return this for chaining
   */
  @NonNull
  public ToStringGenerator append (@NonNull final String sField, final int @Nullable [] aValue)
  {
    _beforeAddField ();
    m_aSB.append (sField).append ('=').append (Arrays.toString (aValue));
    return this;
  }

  /**
   * Append a long field.
   *
   * @param sField
   *        The name of the field. May not be <code>null</code>.
   * @param nValue
   *        The long value.
   * @return this for chaining
   */
  @NonNull
  public ToStringGenerator append (@NonNull final String sField, final long nValue)
  {
    _beforeAddField ();
    m_aSB.append (sField).append ('=').append (nValue);
    return this;
  }

  /**
   * Append a long array field.
   *
   * @param sField
   *        The name of the field. May not be <code>null</code>.
   * @param aValue
   *        The long array value. May be <code>null</code>.
   * @return this for chaining
   */
  @NonNull
  public ToStringGenerator append (@NonNull final String sField, final long @Nullable [] aValue)
  {
    _beforeAddField ();
    m_aSB.append (sField).append ('=').append (Arrays.toString (aValue));
    return this;
  }

  /**
   * Append a short field.
   *
   * @param sField
   *        The name of the field. May not be <code>null</code>.
   * @param nValue
   *        The short value.
   * @return this for chaining
   */
  @NonNull
  public ToStringGenerator append (@NonNull final String sField, final short nValue)
  {
    _beforeAddField ();
    m_aSB.append (sField).append ('=').append (nValue);
    return this;
  }

  /**
   * Append a short array field.
   *
   * @param sField
   *        The name of the field. May not be <code>null</code>.
   * @param aValue
   *        The short array value. May be <code>null</code>.
   * @return this for chaining
   */
  @NonNull
  public ToStringGenerator append (@NonNull final String sField, final short @Nullable [] aValue)
  {
    _beforeAddField ();
    m_aSB.append (sField).append ('=').append (Arrays.toString (aValue));
    return this;
  }

  /**
   * Append a password field. The actual value is masked with {@link #CONSTANT_PASSWORD}.
   *
   * @param sField
   *        The name of the field. May not be <code>null</code>.
   * @return this for chaining
   */
  @NonNull
  public ToStringGenerator appendPassword (@NonNull final String sField)
  {
    return append (sField, CONSTANT_PASSWORD);
  }

  /**
   * Append an enum field.
   *
   * @param sField
   *        The name of the field. May not be <code>null</code>.
   * @param aValue
   *        The enum value. May be <code>null</code>.
   * @return this for chaining
   */
  @NonNull
  public ToStringGenerator append (@NonNull final String sField, @Nullable final Enum <?> aValue)
  {
    return append (sField, String.valueOf (aValue));
  }

  @NonNull
  private ToStringGenerator _appendArray (@NonNull final String sField, @NonNull final Object aValue)
  {
    // Passed value is an array
    final Class <?> aCompType = aValue.getClass ().getComponentType ();
    if (aCompType.isPrimitive ())
    {
      // Assuming byte[] happens most often
      if (aCompType.equals (byte.class))
        return append (sField, (byte []) aValue);
      if (aCompType.equals (boolean.class))
        return append (sField, (boolean []) aValue);
      if (aCompType.equals (char.class))
        return append (sField, (char []) aValue);
      if (aCompType.equals (double.class))
        return append (sField, (double []) aValue);
      if (aCompType.equals (float.class))
        return append (sField, (float []) aValue);
      if (aCompType.equals (int.class))
        return append (sField, (int []) aValue);
      if (aCompType.equals (long.class))
        return append (sField, (long []) aValue);
      if (aCompType.equals (short.class))
        return append (sField, (short []) aValue);
    }
    return append (sField, (Object []) aValue);
  }

  @NonNull
  private String _getObjectValue (@Nullable final Object aValue)
  {
    if (aValue == null)
      return CONSTANT_NULL;
    return EqualsHelper.identityEqual (aValue, m_aSrc) ? CONSTANT_THIS : aValue.toString ();
  }

  /**
   * Append an object field. If the value is an array, it is handled specially.
   *
   * @param sField
   *        The name of the field. May not be <code>null</code>.
   * @param aValue
   *        The object value. May be <code>null</code>.
   * @return this for chaining
   */
  @NonNull
  public ToStringGenerator append (@NonNull final String sField, @Nullable final Object aValue)
  {
    if (aValue != null && aValue.getClass ().isArray ())
      return _appendArray (sField, aValue);

    _beforeAddField ();
    // Avoid endless loop with base object
    m_aSB.append (sField).append ('=').append (_getObjectValue (aValue));
    return this;
  }

  /**
   * Append an object array field.
   *
   * @param sField
   *        The name of the field. May not be <code>null</code>.
   * @param aValue
   *        The object array value. May be <code>null</code>.
   * @return this for chaining
   */
  @NonNull
  public ToStringGenerator append (@NonNull final String sField, @Nullable final Object [] aValue)
  {
    _beforeAddField ();
    m_aSB.append (sField).append ('=');
    if (aValue == null)
      m_aSB.append (CONSTANT_NULL);
    else
    {
      final int nMax = aValue.length - 1;
      if (nMax == -1)
        m_aSB.append ("[]");
      else
      {
        m_aSB.append ('[');
        for (int i = 0;; i++)
        {
          // Avoid endless loop with base object
          m_aSB.append (_getObjectValue (aValue[i]));
          if (i == nMax)
            break;
          m_aSB.append (", ");
        }
        m_aSB.append (']');
      }
    }

    return this;
  }

  /**
   * Conditionally append a boolean field if the filter matches the value.
   *
   * @param sField
   *        The name of the field. May not be <code>null</code>.
   * @param bValue
   *        The boolean value.
   * @param aFilter
   *        The predicate to evaluate. May not be <code>null</code>.
   * @return this for chaining
   */
  @NonNull
  public ToStringGenerator appendIf (@NonNull final String sField,
                                     final boolean bValue,
                                     @NonNull final IBooleanPredicate aFilter)
  {
    return aFilter.test (bValue) ? append (sField, bValue) : this;
  }

  /**
   * Conditionally append a boolean field if the supplier returns <code>true</code>.
   *
   * @param sField
   *        The name of the field. May not be <code>null</code>.
   * @param bValue
   *        The boolean value.
   * @param aFilter
   *        The boolean supplier to evaluate. May not be <code>null</code>.
   * @return this for chaining
   */
  @NonNull
  public ToStringGenerator appendIf (@NonNull final String sField,
                                     final boolean bValue,
                                     @NonNull final BooleanSupplier aFilter)
  {
    return aFilter.getAsBoolean () ? append (sField, bValue) : this;
  }

  /**
   * Conditionally append a char field if the filter matches the value.
   *
   * @param sField
   *        The name of the field. May not be <code>null</code>.
   * @param cValue
   *        The char value.
   * @param aFilter
   *        The predicate to evaluate. May not be <code>null</code>.
   * @return this for chaining
   */
  @NonNull
  public ToStringGenerator appendIf (@NonNull final String sField,
                                     final char cValue,
                                     @NonNull final ICharPredicate aFilter)
  {
    return aFilter.test (cValue) ? append (sField, cValue) : this;
  }

  /**
   * Conditionally append a char field if the supplier returns <code>true</code>.
   *
   * @param sField
   *        The name of the field. May not be <code>null</code>.
   * @param cValue
   *        The char value.
   * @param aFilter
   *        The boolean supplier to evaluate. May not be <code>null</code>.
   * @return this for chaining
   */
  @NonNull
  public ToStringGenerator appendIf (@NonNull final String sField,
                                     final char cValue,
                                     @NonNull final BooleanSupplier aFilter)
  {
    return aFilter.getAsBoolean () ? append (sField, cValue) : this;
  }

  /**
   * Conditionally append an int field if the filter matches the value.
   *
   * @param sField
   *        The name of the field. May not be <code>null</code>.
   * @param nValue
   *        The int value.
   * @param aFilter
   *        The predicate to evaluate. May not be <code>null</code>.
   * @return this for chaining
   */
  @NonNull
  public ToStringGenerator appendIf (@NonNull final String sField,
                                     final int nValue,
                                     @NonNull final IntPredicate aFilter)
  {
    return aFilter.test (nValue) ? append (sField, nValue) : this;
  }

  /**
   * Conditionally append an int field if the supplier returns <code>true</code>.
   *
   * @param sField
   *        The name of the field. May not be <code>null</code>.
   * @param nValue
   *        The int value.
   * @param aFilter
   *        The boolean supplier to evaluate. May not be <code>null</code>.
   * @return this for chaining
   */
  @NonNull
  public ToStringGenerator appendIf (@NonNull final String sField,
                                     final int nValue,
                                     @NonNull final BooleanSupplier aFilter)
  {
    return aFilter.getAsBoolean () ? append (sField, nValue) : this;
  }

  /**
   * Conditionally append a long field if the filter matches the value.
   *
   * @param sField
   *        The name of the field. May not be <code>null</code>.
   * @param nValue
   *        The long value.
   * @param aFilter
   *        The predicate to evaluate. May not be <code>null</code>.
   * @return this for chaining
   */
  @NonNull
  public ToStringGenerator appendIf (@NonNull final String sField,
                                     final long nValue,
                                     @NonNull final LongPredicate aFilter)
  {
    return aFilter.test (nValue) ? append (sField, nValue) : this;
  }

  /**
   * Conditionally append a long field if the supplier returns <code>true</code>.
   *
   * @param sField
   *        The name of the field. May not be <code>null</code>.
   * @param nValue
   *        The long value.
   * @param aFilter
   *        The boolean supplier to evaluate. May not be <code>null</code>.
   * @return this for chaining
   */
  @NonNull
  public ToStringGenerator appendIf (@NonNull final String sField,
                                     final long nValue,
                                     @NonNull final BooleanSupplier aFilter)
  {
    return aFilter.getAsBoolean () ? append (sField, nValue) : this;
  }

  /**
   * Conditionally append a double field if the filter matches the value.
   *
   * @param sField
   *        The name of the field. May not be <code>null</code>.
   * @param dValue
   *        The double value.
   * @param aFilter
   *        The predicate to evaluate. May not be <code>null</code>.
   * @return this for chaining
   */
  @NonNull
  public ToStringGenerator appendIf (@NonNull final String sField,
                                     final double dValue,
                                     @NonNull final DoublePredicate aFilter)
  {
    return aFilter.test (dValue) ? append (sField, dValue) : this;
  }

  /**
   * Conditionally append a double field if the supplier returns <code>true</code>.
   *
   * @param sField
   *        The name of the field. May not be <code>null</code>.
   * @param dValue
   *        The double value.
   * @param aFilter
   *        The boolean supplier to evaluate. May not be <code>null</code>.
   * @return this for chaining
   */
  @NonNull
  public ToStringGenerator appendIf (@NonNull final String sField,
                                     final double dValue,
                                     @NonNull final BooleanSupplier aFilter)
  {
    return aFilter.getAsBoolean () ? append (sField, dValue) : this;
  }

  /**
   * Conditionally append an object field if the filter matches the value.
   *
   * @param <T>
   *        The value type.
   * @param sField
   *        The name of the field. May not be <code>null</code>.
   * @param aValue
   *        The value. May be <code>null</code>.
   * @param aFilter
   *        The predicate to evaluate. May not be <code>null</code>.
   * @return this for chaining
   */
  @NonNull
  public <T> ToStringGenerator appendIf (@NonNull final String sField,
                                         @Nullable final T aValue,
                                         @NonNull final Predicate <? super T> aFilter)
  {
    return aFilter.test (aValue) ? append (sField, aValue) : this;
  }

  /**
   * Conditionally append an object field if the supplier returns <code>true</code>.
   *
   * @param <T>
   *        The value type.
   * @param sField
   *        The name of the field. May not be <code>null</code>.
   * @param aValue
   *        The value. May be <code>null</code>.
   * @param aFilter
   *        The boolean supplier to evaluate. May not be <code>null</code>.
   * @return this for chaining
   */
  @NonNull
  public <T> ToStringGenerator appendIf (@NonNull final String sField,
                                         @Nullable final T aValue,
                                         @NonNull final BooleanSupplier aFilter)
  {
    return aFilter.getAsBoolean () ? append (sField, aValue) : this;
  }

  /**
   * Append an object field only if the value is not <code>null</code>.
   *
   * @param sField
   *        The name of the field. May not be <code>null</code>.
   * @param aValue
   *        The value. May be <code>null</code>.
   * @return this for chaining
   */
  @NonNull
  public ToStringGenerator appendIfNotNull (@NonNull final String sField, @Nullable final Object aValue)
  {
    return aValue == null ? this : append (sField, aValue);
  }

  /**
   * Conditionally append a password field if the supplier returns <code>true</code>.
   *
   * @param sField
   *        The name of the field. May not be <code>null</code>.
   * @param aFilter
   *        The boolean supplier to evaluate. May not be <code>null</code>.
   * @return this for chaining
   */
  @NonNull
  public ToStringGenerator appendPasswordIf (@NonNull final String sField, @NonNull final BooleanSupplier aFilter)
  {
    return aFilter.getAsBoolean () ? appendPassword (sField) : this;
  }

  /**
   * Retrieve the final string representation. Once this method has been called, the closing bracket
   * is appended and subsequent calls return the same result.
   *
   * @return The generated toString value. Never <code>null</code>.
   */
  @NonNull
  public String getToString ()
  {
    if ((m_nIndex & APPENDED_CLOSING_BRACKET) == 0)
    {
      m_nIndex |= APPENDED_CLOSING_BRACKET;
      m_aSB.append (']');
    }
    return m_aSB.toString ();
  }

  /**
   * @deprecated Don't call this; Use {@link #getToString()} instead
   */
  @Override
  @NonNull
  @Deprecated (forRemoval = false)
  public String toString ()
  {
    return getToString ();
  }

  /**
   * Create a {@link ToStringGenerator} for derived classes where the base class also uses the
   * {@link ToStringGenerator}. This avoids that the implementing class name is emitted more than
   * once.
   *
   * @param sSuperToString
   *        Always pass in <code>super.toString ()</code>
   * @return Never <code>null</code>
   */
  @NonNull
  public static ToStringGenerator getDerived (@NonNull final String sSuperToString)
  {
    // We don't need the object if "super.toString" is involved, because in
    // super.toString the object is already emitted!
    return new ToStringGenerator (null)._appendSuper (sSuperToString);
  }
}
