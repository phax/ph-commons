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
package com.helger.typeconvert.trait;

import java.math.BigDecimal;
import java.math.BigInteger;
import java.sql.Blob;
import java.sql.Clob;
import java.sql.Date;
import java.sql.NClob;
import java.sql.RowId;
import java.sql.Time;
import java.sql.Timestamp;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;

import org.jspecify.annotations.NonNull;
import org.jspecify.annotations.Nullable;

import com.helger.annotation.Nonnegative;
import com.helger.annotation.style.ReturnsMutableCopy;
import com.helger.base.reflection.GenericReflection;
import com.helger.collection.commons.CommonsArrayList;
import com.helger.collection.commons.CommonsLinkedHashSet;
import com.helger.collection.commons.ICommonsList;
import com.helger.collection.commons.ICommonsOrderedSet;
import com.helger.typeconvert.TypeConverterException;
import com.helger.typeconvert.impl.TypeConverter;

/**
 * A generic convert Object to anything with convenience API.
 *
 * @author Philip Helger
 */
@FunctionalInterface
public interface IGetterByIndexTrait
{
  /**
   * Get the value at the specified index.
   *
   * @param nIndex
   *        The index to be accessed. Should be &ge; 0.
   * @return The value at the specified index. No <code>null</code> constraints applicable.
   */
  @Nullable
  Object getValue (@Nonnegative int nIndex);

  /**
   * @param nIndex
   *        The index to be accessed. Should be &ge; 0.
   * @return The class of the value or <code>null</code> if no value is contained.
   */
  @Nullable
  default Class <?> getValueClass (@Nonnegative final int nIndex)
  {
    final Object aValue = getValue (nIndex);
    return aValue == null ? null : aValue.getClass ();
  }

  /**
   * @param nIndex
   *        The index to be accessed. Should be &ge; 0.
   * @return <code>true</code> if the value is not <code>null</code>. Same as
   *         <code>getValue()!=null</code>.
   */
  default boolean hasValue (@Nonnegative final int nIndex)
  {
    return getValue (nIndex) != null;
  }

  /**
   * @param nIndex
   *        The index to be accessed. Should be &ge; 0.
   * @return <code>true</code> if the value is <code>null</code>. Same as
   *         <code>getValue()==null</code>.
   */
  default boolean hasNoValue (@Nonnegative final int nIndex)
  {
    return getValue (nIndex) == null;
  }

  /**
   * Get the contained value casted to the return type.
   *
   * @param nIndex
   *        The index to be accessed. Should be &ge; 0.
   * @return The object value casted to the passed class. May be <code>null</code> if the contained
   *         value is <code>null</code>.
   * @throws ClassCastException
   *         in case the value types are not convertible
   * @param <T>
   *        Destination type
   */
  @Nullable
  default <T> T getCastedValue (@Nonnegative final int nIndex)
  {
    return GenericReflection.uncheckedCast (getValue (nIndex));
  }

  /**
   * Get the contained value casted to the return type.
   *
   * @param nIndex
   *        The index to be accessed. Should be &ge; 0.
   * @param aDefault
   *        The value to be returned if the retrieved value is <code>null</code> .
   * @return The object value casted to the passed class. May be <code>null</code> if the contained
   *         value is <code>null</code>.
   * @throws ClassCastException
   *         in case the value types are not convertible
   * @param <T>
   *        Destination type
   */
  @Nullable
  default <T> T getCastedValue (@Nonnegative final int nIndex, @Nullable final T aDefault)
  {
    final Object aValue = getValue (nIndex);
    return aValue == null ? aDefault : GenericReflection.uncheckedCast (aValue);
  }

  /**
   * Get the contained value casted to the specified class.
   *
   * @param nIndex
   *        The index to be accessed. Should be &ge; 0.
   * @param aClass
   *        The class to cast to.
   * @return The object value casted to the passed class. May be <code>null</code> if the contained
   *         value is <code>null</code>.
   * @throws ClassCastException
   *         in case the value types are not convertible
   * @param <T>
   *        Destination type
   */
  @Nullable
  default <T> T getCastedValue (@Nonnegative final int nIndex, @NonNull final Class <T> aClass)
  {
    return aClass.cast (getValue (nIndex));
  }

  /**
   * Get the contained value casted to the specified class.
   *
   * @param nIndex
   *        The index to be accessed. Should be &ge; 0.
   * @param aDefault
   *        The value to be returned if the retrieved value is <code>null</code> .
   * @param aClass
   *        The class to cast to.
   * @return The object value casted to the passed class. May be <code>null</code> if the contained
   *         value is <code>null</code>.
   * @throws ClassCastException
   *         in case the value types are not convertible
   * @param <T>
   *        Destination type
   */
  @Nullable
  default <T> T getCastedValue (@Nonnegative final int nIndex,
                                @Nullable final T aDefault,
                                @NonNull final Class <T> aClass)
  {
    final Object aValue = getValue (nIndex);
    return aValue == null ? aDefault : aClass.cast (aValue);
  }

  /**
   * Get the contained value casted to the specified class, but only if the cast is possible.
   *
   * @param nIndex
   *        The index to be accessed. Should be &ge; 0.
   * @param aClass
   *        The class to cast to.
   * @return The object value casted to the passed class. May be <code>null</code> if the contained
   *         value is <code>null</code>.
   * @throws ClassCastException
   *         in case the value types are not convertible
   * @param <T>
   *        Destination type
   */
  @Nullable
  default <T> T getSafeCastedValue (@Nonnegative final int nIndex, @NonNull final Class <T> aClass)
  {
    return getSafeCastedValue (nIndex, null, aClass);
  }

  /**
   * Implement this method to handle cases of {@link #getSafeCastedValue(int, Object, Class)} that
   * failed because invalid provided class.
   *
   * <pre>
   * "Index '" + nIndex + "' is present, but not as a " + aClass + " but as a " + aValue.getClass ()
   * </pre>
   *
   * @param nIndex
   *        The index to be accessed. Should be &ge; 0.
   * @param aClass
   *        The class that was desired
   * @param aValue
   *        The value that was retrieved and cannot be casted to the class
   * @since 9.0.1
   */
  default void onSafeCastError (@Nonnegative final int nIndex,
                                @NonNull final Class <?> aClass,
                                @NonNull final Object aValue)
  {
    // empty
  }

  /**
   * Get the contained value casted to the specified class, but only if the cast is possible.
   *
   * @param nIndex
   *        The index to be accessed. Should be &ge; 0.
   * @param aDefault
   *        The value to be returned if the retrieved value is <code>null</code> .
   * @param aClass
   *        The class to cast to.
   * @return The object value casted to the passed class. May be <code>null</code> if the contained
   *         value is <code>null</code>.
   * @throws ClassCastException
   *         in case the value types are not convertible
   * @param <T>
   *        Destination type
   */
  @Nullable
  default <T> T getSafeCastedValue (@Nonnegative final int nIndex,
                                    @Nullable final T aDefault,
                                    @NonNull final Class <T> aClass)
  {
    final Object aValue = getValue (nIndex);
    final T ret = aValue != null && aClass.isAssignableFrom (aValue.getClass ()) ? aClass.cast (aValue) : aDefault;
    if (ret == null && aValue != null)
      onSafeCastError (nIndex, aClass, aValue);
    return ret;
  }

  /**
   * Get the contained value converted using TypeConverter to the passed class.
   *
   * @param nIndex
   *        The index to be accessed. Should be &ge; 0.
   * @param aClass
   *        The class to convert to.
   * @return The object value casted to the passed class. May be <code>null</code> if the contained
   *         value is <code>null</code>.
   * @throws TypeConverterException
   *         in case of an error
   * @param <T>
   *        Destination type
   */
  @Nullable
  default <T> T getConvertedValue (@Nonnegative final int nIndex, @NonNull final Class <T> aClass)
  {
    return TypeConverter.convert (getValue (nIndex), aClass);
  }

  /**
   * Get the contained value converted using TypeConverter to the passed class.
   *
   * @param nIndex
   *        The index to be accessed. Should be &ge; 0.
   * @param aDefault
   *        The value to be returned if the retrieved value is <code>null</code> or if type
   *        conversion fails.
   * @param aClass
   *        The class to convert to.
   * @return The object value casted to the passed class. May be <code>null</code> if the contained
   *         value is <code>null</code>.
   * @throws TypeConverterException
   *         in case of an error
   * @param <T>
   *        Destination type
   */
  @Nullable
  default <T> T getConvertedValue (@Nonnegative final int nIndex,
                                   @Nullable final T aDefault,
                                   @NonNull final Class <T> aClass)
  {
    final Object aValue = getValue (nIndex);
    return aValue == null ? aDefault : TypeConverter.convert (aValue, aClass, aDefault);
  }

  /**
   * @param nIndex
   *        The index to be accessed. Should be &ge; 0.
   * @return The value converted to a <code>boolean</code>.
   * @throws TypeConverterException
   *         if the value is <code>null</code> or conversion fails
   */
  default boolean getAsBoolean (@Nonnegative final int nIndex)
  {
    // throws TypeConverterException if value is null
    return TypeConverter.convertToBoolean (getValue (nIndex));
  }

  /**
   * @param nIndex
   *        The index to be accessed. Should be &ge; 0.
   * @param bDefault
   *        The default value to use if conversion fails.
   * @return The value converted to a <code>boolean</code>, or the default value.
   */
  default boolean getAsBoolean (@Nonnegative final int nIndex, final boolean bDefault)
  {
    return TypeConverter.convertToBoolean (getValue (nIndex), bDefault);
  }

  /**
   * @param nIndex
   *        The index to be accessed. Should be &ge; 0.
   * @return The value converted to a <code>byte</code>.
   * @throws TypeConverterException
   *         if the value is <code>null</code> or conversion fails
   */
  default byte getAsByte (@Nonnegative final int nIndex)
  {
    // throws TypeConverterException if value is null
    return TypeConverter.convertToByte (getValue (nIndex));
  }

  /**
   * @param nIndex
   *        The index to be accessed. Should be &ge; 0.
   * @param nDefault
   *        The default value to use if conversion fails.
   * @return The value converted to a <code>byte</code>, or the default value.
   */
  default byte getAsByte (@Nonnegative final int nIndex, final byte nDefault)
  {
    return TypeConverter.convertToByte (getValue (nIndex), nDefault);
  }

  /**
   * @param nIndex
   *        The index to be accessed. Should be &ge; 0.
   * @return The value converted to a <code>char</code>.
   * @throws TypeConverterException
   *         if the value is <code>null</code> or conversion fails
   */
  default char getAsChar (@Nonnegative final int nIndex)
  {
    // throws TypeConverterException if value is null
    return TypeConverter.convertToChar (getValue (nIndex));
  }

  /**
   * @param nIndex
   *        The index to be accessed. Should be &ge; 0.
   * @param cDefault
   *        The default value to use if conversion fails.
   * @return The value converted to a <code>char</code>, or the default value.
   */
  default char getAsChar (@Nonnegative final int nIndex, final char cDefault)
  {
    return TypeConverter.convertToChar (getValue (nIndex), cDefault);
  }

  /**
   * @param nIndex
   *        The index to be accessed. Should be &ge; 0.
   * @return The value converted to a <code>double</code>.
   * @throws TypeConverterException
   *         if the value is <code>null</code> or conversion fails
   */
  default double getAsDouble (@Nonnegative final int nIndex)
  {
    // throws TypeConverterException if value is null
    return TypeConverter.convertToDouble (getValue (nIndex));
  }

  /**
   * @param nIndex
   *        The index to be accessed. Should be &ge; 0.
   * @param dDefault
   *        The default value to use if conversion fails.
   * @return The value converted to a <code>double</code>, or the default value.
   */
  default double getAsDouble (@Nonnegative final int nIndex, final double dDefault)
  {
    return TypeConverter.convertToDouble (getValue (nIndex), dDefault);
  }

  /**
   * @param nIndex
   *        The index to be accessed. Should be &ge; 0.
   * @return The value converted to a <code>float</code>.
   * @throws TypeConverterException
   *         if the value is <code>null</code> or conversion fails
   */
  default float getAsFloat (@Nonnegative final int nIndex)
  {
    // throws TypeConverterException if value is null
    return TypeConverter.convertToFloat (getValue (nIndex));
  }

  /**
   * @param nIndex
   *        The index to be accessed. Should be &ge; 0.
   * @param fDefault
   *        The default value to use if conversion fails.
   * @return The value converted to a <code>float</code>, or the default value.
   */
  default float getAsFloat (@Nonnegative final int nIndex, final float fDefault)
  {
    return TypeConverter.convertToFloat (getValue (nIndex), fDefault);
  }

  /**
   * @param nIndex
   *        The index to be accessed. Should be &ge; 0.
   * @return The value converted to an <code>int</code>.
   * @throws TypeConverterException
   *         if the value is <code>null</code> or conversion fails
   */
  default int getAsInt (@Nonnegative final int nIndex)
  {
    // throws TypeConverterException if value is null
    return TypeConverter.convertToInt (getValue (nIndex));
  }

  /**
   * @param nIndex
   *        The index to be accessed. Should be &ge; 0.
   * @param nDefault
   *        The default value to use if conversion fails.
   * @return The value converted to an <code>int</code>, or the default value.
   */
  default int getAsInt (@Nonnegative final int nIndex, final int nDefault)
  {
    return TypeConverter.convertToInt (getValue (nIndex), nDefault);
  }

  /**
   * @param nIndex
   *        The index to be accessed. Should be &ge; 0.
   * @return The value converted to a <code>long</code>.
   * @throws TypeConverterException
   *         if the value is <code>null</code> or conversion fails
   */
  default long getAsLong (@Nonnegative final int nIndex)
  {
    // throws TypeConverterException if value is null
    return TypeConverter.convertToLong (getValue (nIndex));
  }

  /**
   * @param nIndex
   *        The index to be accessed. Should be &ge; 0.
   * @param nDefault
   *        The default value to use if conversion fails.
   * @return The value converted to a <code>long</code>, or the default value.
   */
  default long getAsLong (@Nonnegative final int nIndex, final long nDefault)
  {
    return TypeConverter.convertToLong (getValue (nIndex), nDefault);
  }

  /**
   * @param nIndex
   *        The index to be accessed. Should be &ge; 0.
   * @return The value converted to a <code>short</code>.
   * @throws TypeConverterException
   *         if the value is <code>null</code> or conversion fails
   */
  default short getAsShort (@Nonnegative final int nIndex)
  {
    // throws TypeConverterException if value is null
    return TypeConverter.convertToShort (getValue (nIndex));
  }

  /**
   * @param nIndex
   *        The index to be accessed. Should be &ge; 0.
   * @param nDefault
   *        The default value to use if conversion fails.
   * @return The value converted to a <code>short</code>, or the default value.
   */
  default short getAsShort (@Nonnegative final int nIndex, final short nDefault)
  {
    return TypeConverter.convertToShort (getValue (nIndex), nDefault);
  }

  /**
   * @param nIndex
   *        The index to be accessed. Should be &ge; 0.
   * @return <code>getConvertedValue (nIndex,null,String.class)</code>
   * @see #getConvertedValue(int,Object,Class)
   */
  @Nullable
  default String getAsString (@Nonnegative final int nIndex)
  {
    return getConvertedValue (nIndex, null, String.class);
  }

  /**
   * @param nIndex
   *        The index to be accessed. Should be &ge; 0.
   * @param sDefault
   *        The value to be returned if the retrieved value is <code>null</code> .
   * @return <code>getConvertedValue (nIndex,sDefault, String.class)</code>
   * @see #getConvertedValue(int,Object,Class)
   */
  @Nullable
  default String getAsString (@Nonnegative final int nIndex, @Nullable final String sDefault)
  {
    return getConvertedValue (nIndex, sDefault, String.class);
  }

  /**
   * Check if a attribute with the given name is present in the request and has the specified value.
   *
   * @param nIndex
   *        The index to be accessed. Should be &ge; 0.
   * @param sDesiredValue
   *        The value to be matched
   * @return <code>true</code> if an attribute with the given name is present and has the desired
   *         value
   */
  default boolean hasStringValue (@Nonnegative final int nIndex, @Nullable final String sDesiredValue)
  {
    return hasStringValue (nIndex, sDesiredValue, false);
  }

  /**
   * Check if a attribute with the given name is present in the request and has the specified value.
   * If no such attribute is present, the passed default value is returned.
   *
   * @param nIndex
   *        The index to be accessed. Should be &ge; 0.
   * @param sDesiredValue
   *        The value to be matched
   * @param bDefault
   *        the default value to be returned, if the specified attribute is not present
   * @return <code>true</code> if an attribute with the given name is present and has the desired
   *         value, <code>false</code> if the attribute is present but has a different value. If the
   *         attribute is not present, the default value is returned.
   */
  default boolean hasStringValue (@Nonnegative final int nIndex,
                                  @Nullable final String sDesiredValue,
                                  final boolean bDefault)
  {
    final String sValue = getAsString (nIndex);
    return sValue == null ? bDefault : sValue.equals (sDesiredValue);
  }

  /**
   * @param nIndex
   *        The index to be accessed. Should be &ge; 0.
   * @return <code>getConvertedValue (nIndex,null,char[].class)</code>
   * @see #getConvertedValue(int,Object,Class)
   */
  default char @Nullable [] getAsCharArray (@Nonnegative final int nIndex)
  {
    return getConvertedValue (nIndex, null, char [].class);
  }

  /**
   * @param nIndex
   *        The index to be accessed. Should be &ge; 0.
   * @param aDefault
   *        The value to be returned if the retrieved value is <code>null</code> .
   * @return <code>getConvertedValue (nIndex,aDefault, char[].class)</code>
   * @see #getConvertedValue(int,Object,Class)
   */
  default char @Nullable [] getAsCharArray (@Nonnegative final int nIndex, final char @Nullable [] aDefault)
  {
    return getConvertedValue (nIndex, aDefault, char [].class);
  }

  /**
   * @param nIndex
   *        The index to be accessed. Should be &ge; 0.
   * @return <code>getConvertedValue (nIndex,null,BigDecimal.class)</code>
   * @see #getConvertedValue(int,Object,Class)
   */
  @Nullable
  default BigDecimal getAsBigDecimal (@Nonnegative final int nIndex)
  {
    return getConvertedValue (nIndex, null, BigDecimal.class);
  }

  /**
   * @param nIndex
   *        The index to be accessed. Should be &ge; 0.
   * @param aDefault
   *        The value to be returned if the retrieved value is <code>null</code> .
   * @return <code>getConvertedValue (nIndex,aDefault,BigDecimal.class)</code>
   * @see #getConvertedValue(int,Object,Class)
   */
  @Nullable
  default BigDecimal getAsBigDecimal (@Nonnegative final int nIndex, @Nullable final BigDecimal aDefault)
  {
    return getConvertedValue (nIndex, aDefault, BigDecimal.class);
  }

  /**
   * @param nIndex
   *        The index to be accessed. Should be &ge; 0.
   * @return <code>getConvertedValue (nIndex,null,BigInteger.class)</code>
   * @see #getConvertedValue(int,Object,Class)
   */
  @Nullable
  default BigInteger getAsBigInteger (@Nonnegative final int nIndex)
  {
    return getConvertedValue (nIndex, null, BigInteger.class);
  }

  /**
   * @param nIndex
   *        The index to be accessed. Should be &ge; 0.
   * @param aDefault
   *        The value to be returned if the retrieved value is <code>null</code> .
   * @return <code>getConvertedValue (nIndex,aDefault,BigInteger.class)</code>
   * @see #getConvertedValue(int,Object,Class)
   */
  @Nullable
  default BigInteger getAsBigInteger (@Nonnegative final int nIndex, @Nullable final BigInteger aDefault)
  {
    return getConvertedValue (nIndex, aDefault, BigInteger.class);
  }

  /**
   * @param nIndex
   *        The index to be accessed. Should be &ge; 0.
   * @return <code>getConvertedValue (nIndex,null,LocalDate.class)</code>
   * @see #getConvertedValue(int,Object,Class)
   */
  @Nullable
  default LocalDate getAsLocalDate (@Nonnegative final int nIndex)
  {
    return getConvertedValue (nIndex, null, LocalDate.class);
  }

  /**
   * @param nIndex
   *        The index to be accessed. Should be &ge; 0.
   * @param aDefault
   *        The value to be returned if the retrieved value is <code>null</code> .
   * @return <code>getConvertedValue (nIndex,aDefault,LocalDate.class)</code>
   * @see #getConvertedValue(int,Object,Class)
   */
  @Nullable
  default LocalDate getAsLocalDate (@Nonnegative final int nIndex, @Nullable final LocalDate aDefault)
  {
    return getConvertedValue (nIndex, aDefault, LocalDate.class);
  }

  /**
   * @param nIndex
   *        The index to be accessed. Should be &ge; 0.
   * @return <code>getConvertedValue (nIndex,null,LocalTime.class)</code>
   * @see #getConvertedValue(int,Object,Class)
   */
  @Nullable
  default LocalTime getAsLocalTime (@Nonnegative final int nIndex)
  {
    return getConvertedValue (nIndex, null, LocalTime.class);
  }

  /**
   * @param nIndex
   *        The index to be accessed. Should be &ge; 0.
   * @param aDefault
   *        The value to be returned if the retrieved value is <code>null</code> .
   * @return <code>getConvertedValue (nIndex,aDefault,LocalTime.class)</code>
   * @see #getConvertedValue(int,Object,Class)
   */
  @Nullable
  default LocalTime getAsLocalTime (@Nonnegative final int nIndex, @Nullable final LocalTime aDefault)
  {
    return getConvertedValue (nIndex, aDefault, LocalTime.class);
  }

  /**
   * @param nIndex
   *        The index to be accessed. Should be &ge; 0.
   * @return <code>getConvertedValue (nIndex,null,LocalDateTime.class)</code>
   * @see #getConvertedValue(int,Object,Class)
   */
  @Nullable
  default LocalDateTime getAsLocalDateTime (@Nonnegative final int nIndex)
  {
    return getConvertedValue (nIndex, null, LocalDateTime.class);
  }

  /**
   * @param nIndex
   *        The index to be accessed. Should be &ge; 0.
   * @param aDefault
   *        The value to be returned if the retrieved value is <code>null</code> .
   * @return <code>getConvertedValue (nIndex,aDefault,LocalDateTime.class)</code>
   * @see #getConvertedValue(int,Object,Class)
   */
  @Nullable
  default LocalDateTime getAsLocalDateTime (@Nonnegative final int nIndex, @Nullable final LocalDateTime aDefault)
  {
    return getConvertedValue (nIndex, aDefault, LocalDateTime.class);
  }

  /**
   * @param nIndex
   *        The index to be accessed. Should be &ge; 0.
   * @return <code>getConvertedValue (nIndex,null,byte[].class)</code>
   * @see #getConvertedValue(int,Object,Class)
   */
  default byte @Nullable [] getAsByteArray (@Nonnegative final int nIndex)
  {
    return getConvertedValue (nIndex, null, byte [].class);
  }

  /**
   * @param nIndex
   *        The index to be accessed. Should be &ge; 0.
   * @return <code>getConvertedValue (nIndex,null,Boolean.class)</code>
   * @see #getConvertedValue(int,Object,Class)
   */
  @Nullable
  default Boolean getAsBooleanObj (@Nonnegative final int nIndex)
  {
    return getConvertedValue (nIndex, null, Boolean.class);
  }

  /**
   * @param nIndex
   *        The index to be accessed. Should be &ge; 0.
   * @return <code>getConvertedValue (nIndex,null,Byte.class)</code>
   * @see #getConvertedValue(int,Object,Class)
   */
  @Nullable
  default Byte getAsByteObj (@Nonnegative final int nIndex)
  {
    return getConvertedValue (nIndex, null, Byte.class);
  }

  /**
   * @param nIndex
   *        The index to be accessed. Should be &ge; 0.
   * @return <code>getConvertedValue (nIndex,null,Character.class)</code>
   * @see #getConvertedValue(int,Object,Class)
   */
  @Nullable
  default Character getAsCharObj (@Nonnegative final int nIndex)
  {
    return getConvertedValue (nIndex, null, Character.class);
  }

  /**
   * @param nIndex
   *        The index to be accessed. Should be &ge; 0.
   * @return <code>getConvertedValue (nIndex,null,Double.class)</code>
   * @see #getConvertedValue(int,Object,Class)
   */
  @Nullable
  default Double getAsDoubleObj (@Nonnegative final int nIndex)
  {
    return getConvertedValue (nIndex, null, Double.class);
  }

  /**
   * @param nIndex
   *        The index to be accessed. Should be &ge; 0.
   * @return <code>getConvertedValue (nIndex,null,Float.class)</code>
   * @see #getConvertedValue(int,Object,Class)
   */
  @Nullable
  default Float getAsFloatObj (@Nonnegative final int nIndex)
  {
    return getConvertedValue (nIndex, null, Float.class);
  }

  /**
   * @param nIndex
   *        The index to be accessed. Should be &ge; 0.
   * @return <code>getConvertedValue (nIndex,null,Integer.class)</code>
   * @see #getConvertedValue(int,Object,Class)
   */
  @Nullable
  default Integer getAsIntObj (@Nonnegative final int nIndex)
  {
    return getConvertedValue (nIndex, null, Integer.class);
  }

  /**
   * @param nIndex
   *        The index to be accessed. Should be &ge; 0.
   * @return <code>getConvertedValue (nIndex,null,Long.class)</code>
   * @see #getConvertedValue(int,Object,Class)
   */
  @Nullable
  default Long getAsLongObj (@Nonnegative final int nIndex)
  {
    return getConvertedValue (nIndex, null, Long.class);
  }

  /**
   * @param nIndex
   *        The index to be accessed. Should be &ge; 0.
   * @return <code>getConvertedValue (nIndex,null,Short.class)</code>
   * @see #getConvertedValue(int,Object,Class)
   */
  @Nullable
  default Short getAsShortObj (@Nonnegative final int nIndex)
  {
    return getConvertedValue (nIndex, null, Short.class);
  }

  /**
   * @param nIndex
   *        The index to be accessed. Should be &ge; 0.
   * @return <code>getConvertedValue (nIndex,null,Blob.class)</code>
   * @see #getConvertedValue(int,Object,Class)
   */
  @Nullable
  default Blob getAsSqlBlob (@Nonnegative final int nIndex)
  {
    return getConvertedValue (nIndex, null, java.sql.Blob.class);
  }

  /**
   * @param nIndex
   *        The index to be accessed. Should be &ge; 0.
   * @return <code>getConvertedValue (nIndex,null,Clob.class)</code>
   * @see #getConvertedValue(int,Object,Class)
   */
  @Nullable
  default Clob getAsSqlClob (@Nonnegative final int nIndex)
  {
    return getConvertedValue (nIndex, null, java.sql.Clob.class);
  }

  /**
   * @param nIndex
   *        The index to be accessed. Should be &ge; 0.
   * @return <code>getConvertedValue (nIndex,null,Date.class)</code>
   * @see #getConvertedValue(int,Object,Class)
   */
  @Nullable
  default Date getAsSqlDate (@Nonnegative final int nIndex)
  {
    return getConvertedValue (nIndex, null, java.sql.Date.class);
  }

  /**
   * @param nIndex
   *        The index to be accessed. Should be &ge; 0.
   * @return <code>getConvertedValue (nIndex,null,NClob.class)</code>
   * @see #getConvertedValue(int,Object,Class)
   */
  @Nullable
  default NClob getAsSqlNClob (@Nonnegative final int nIndex)
  {
    return getConvertedValue (nIndex, null, java.sql.NClob.class);
  }

  /**
   * @param nIndex
   *        The index to be accessed. Should be &ge; 0.
   * @return <code>getConvertedValue (nIndex,null,RowId.class)</code>
   * @see #getConvertedValue(int,Object,Class)
   */
  @Nullable
  default RowId getAsSqlRowId (@Nonnegative final int nIndex)
  {
    return getConvertedValue (nIndex, null, java.sql.RowId.class);
  }

  /**
   * @param nIndex
   *        The index to be accessed. Should be &ge; 0.
   * @return <code>getConvertedValue (nIndex,null,Time.class)</code>
   * @see #getConvertedValue(int,Object,Class)
   */
  @Nullable
  default Time getAsSqlTime (@Nonnegative final int nIndex)
  {
    return getConvertedValue (nIndex, null, java.sql.Time.class);
  }

  /**
   * @param nIndex
   *        The index to be accessed. Should be &ge; 0.
   * @return <code>getConvertedValue (nIndex,null,Timestamp.class)</code>
   * @see #getConvertedValue(int,Object,Class)
   */
  @Nullable
  default Timestamp getAsSqlTimestamp (@Nonnegative final int nIndex)
  {
    return getConvertedValue (nIndex, null, java.sql.Timestamp.class);
  }

  /**
   * Get a list of all attribute values with the same name.
   *
   * @param nIndex
   *        The index to be accessed. Should be &ge; 0.
   * @return <code>null</code> if no such attribute value exists
   */
  @Nullable
  @ReturnsMutableCopy
  default ICommonsList <String> getAsStringList (@Nonnegative final int nIndex)
  {
    return getAsStringList (nIndex, null);
  }

  /**
   * Get a list of all attribute values with the same name.
   *
   * @param nIndex
   *        The index to be accessed. Should be &ge; 0.
   * @param aDefault
   *        The default value to be returned, if no such attribute is present.
   * @return <code>aDefault</code> if no such attribute value exists
   */
  @Nullable
  @ReturnsMutableCopy
  default ICommonsList <String> getAsStringList (@Nonnegative final int nIndex,
                                                 @Nullable final ICommonsList <String> aDefault)
  {
    final Object aValue = getValue (nIndex);
    if (aValue != null)
    {
      if (aValue instanceof final String [] aArray)
      {
        // multiple values passed in the request
        return new CommonsArrayList <> (aArray);
      }
      if (aValue instanceof final String sValue)
      {
        // single value passed in the request
        return new CommonsArrayList <> (sValue);
      }
    }
    return aDefault;
  }

  /**
   * Get a set of all attribute values with the same name.
   *
   * @param nIndex
   *        The index to be accessed. Should be &ge; 0.
   * @return <code>null</code> if no such attribute value exists
   */
  @Nullable
  @ReturnsMutableCopy
  default ICommonsOrderedSet <String> getAsStringSet (@Nonnegative final int nIndex)
  {
    return getAsStringSet (nIndex, null);
  }

  /**
   * Get a set of all attribute values with the same name.
   *
   * @param nIndex
   *        The index to be accessed. Should be &ge; 0.
   * @param aDefault
   *        The default value to be returned, if no such attribute is present.
   * @return <code>aDefault</code> if no such attribute value exists
   */
  @Nullable
  @ReturnsMutableCopy
  default ICommonsOrderedSet <String> getAsStringSet (@Nonnegative final int nIndex,
                                                      @Nullable final ICommonsOrderedSet <String> aDefault)
  {
    final Object aValue = getValue (nIndex);
    if (aValue != null)
    {
      if (aValue instanceof final String [] aArray)
      {
        // multiple values passed in the request
        return new CommonsLinkedHashSet <> (aArray);
      }
      if (aValue instanceof final String sValue)
      {
        // single value passed in the request
        return new CommonsLinkedHashSet <> (sValue);
      }
    }
    return aDefault;
  }
}
