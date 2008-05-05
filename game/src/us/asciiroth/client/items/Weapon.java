/**
 * Copyright 2008 Alx Dark
 * 
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 * 
 *     http://www.apache.org/licenses/LICENSE-2.0
 *     
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.    
 */
package us.asciiroth.client.items;

/**
 * Marker interface for weapons. There are one or two cases where
 * these must be distinguished as a type. We include both melee and
 * ranged weapons, although in the game this is slightly odd. For example,
 * NPCs go hostile if you touch them with a bow, even though this isn't
 * exactly an attack.
 */
public interface Weapon {}
