/*
 * Copyright (C) 2024 Qiplat Team All rights reserved.
 *
 *     This program is partially open-source software: you can redistribute it and/or modify
 *     it under the terms of the GNU General Public License as published by
 *     the Free Software Foundation, either version 3 of the License, or
 *     (at your option) any later version.
 *
 *     This program is distributed in the hope that it will be useful,
 *     but WITHOUT ANY WARRANTY; without even the implied warranty of
 *     MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 *     GNU General Public License for more details.
 *
 *     You should have received a copy of the GNU General Public License
 *     along with this program.  If not, see <https://www.gnu.org/licenses/>.
 */

package com.rapid.api.lang.engine.highlight.token;

public interface IdentifierToken{
	int LPAREN = 0;
	int RPAREN = 1;
	int LBRACE = 2;
	int RBRACE = 3;
	int LBRACK = 4;
	int RBRACK = 5;
	int SEMICOLON = 6;
	int COMMA = 7;
	int DOT = 8;
	int ELLIPSIS = 9;
	int AT = 10;
	int EQ = 11;
	int GT = 12;
	int LT = 13;
	int NOT = 14;
	int COMP = 15;
	int QUESTION = 16;
	int COLON = 17;
	int EQEQ = 18;
	int LTEQ = 19;
	int GTEQ = 20;
	int NOTEQ = 21;
	int ANDAND = 22;
	int OROR = 23;
	int PLUS = 24;
	int MINUS = 25;
	int MULT = 26;
	int DIV = 27;
	int AND = 28;
	int OR = 29;
	int XOR = 30;
	int MOD = 31;
	int SHARP = 32;
	int LSHIFT = 33;
	int RSHIFT = 34;
	int PLUSEQ = 35;
	int MINUSEQ = 36;
	int MULTEQ = 37;
	int DIVEQ = 38;
	int ANDEQ = 39;
	int OREQ = 40;
	int XOREQ = 41;
	int MODEQ = 42;
	int LSHIFTEQ = 43;
	int RSHIFTEQ = 44;
	int CHARACTER_LITERAL = 45;
	int INTEGER_LITERAL = 46;
	int FLOATING_POINT_LITERAL = 47;
	int WHITESPACE = 48;
	int NEWLINE = 49;
	int IDENTIFIER = 50;
	int BAD_CHARACTER = 51;
	int STRING = 52;
	int EOF = 53;

}